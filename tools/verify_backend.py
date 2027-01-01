"""Run against a disposable local PostgreSQL cluster and SMTP inbox after mvn clean package."""
import base64
import contextlib
import datetime
import email
import email.policy
import http.client
import json
import os
import re
import secrets
import socket
import socketserver
import subprocess
import tempfile
import threading
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

JAR = Path(__file__).resolve().parents[1] / "target/carwash-backend-1.0.0.jar"
LOCAL = "127.0.0.1"
PASSWORD = secrets.token_hex(18)
ADMIN = "admin@example.test"


def port():
    with socket.socket() as sock:
        sock.bind((LOCAL, 0))
        return sock.getsockname()[1]


class Inbox(socketserver.StreamRequestHandler):
    """Accept mail from the local application in memory. Never relay it."""

    def handle(self):
        self.connection.settimeout(5)
        self.wfile.write(b"220 localhost test inbox\r\n")
        for line in self.rfile:
            if line.startswith(b"QUIT"):
                self.wfile.write(b"221 Bye\r\n")
                break
            if line.startswith(b"DATA"):
                self.wfile.write(b"354 Send message\r\n")
                body = bytearray()
                for part in self.rfile:
                    if part == b".\r\n":
                        break
                    body.extend(part)
                msg = email.message_from_bytes(bytes(body), policy=email.policy.default)
                self.server.messages.append(msg)
            self.wfile.write(b"250 localhost\r\n")


@contextlib.contextmanager
def database(root):
    data = str(root / "db")
    db_port = port()
    secret = secrets.token_hex(24)
    pwfile = root / "pw"
    pwfile.write_text(secret + "\n")
    subprocess.run(["initdb", "-D", data, "-U", "carwash_test", "--locale=C", "-E", "UTF8",
                    "--auth-local=trust", "--auth-host=scram-sha-256", f"--pwfile={pwfile}"],
                   check=True, stdout=subprocess.DEVNULL)
    pg = ["pg_ctl", "-D", data, "-w"]
    subprocess.run(pg + ["-l", str(root / "pg.log"), "-o",
                         f'-k "{root}" -h {LOCAL} -p {db_port}', "start"], check=True)
    try:
        yield dict(DB_USERNAME="carwash_test", DB_PASSWORD=secret,
                   DB_URL=f"jdbc:postgresql://{LOCAL}:{db_port}/postgres",
                   JWT_SECRET=base64.b64encode(os.urandom(32)).decode())
    finally:
        subprocess.run(pg + ["-m", "fast", "stop"], check=True)


@contextlib.contextmanager
def app(root, db, smtp, enabled):
    api_port = port()
    env = dict(PATH=os.environ["PATH"], **db, APP_ADMIN_EMAIL=ADMIN, APP_ADMIN_PASSWORD=PASSWORD,
               APP_VERSION1_ENABLED=str(enabled).lower(), SERVER_ADDRESS=LOCAL, SERVER_PORT=str(api_port),
               SMTP_HOST=LOCAL, SMTP_PORT=str(smtp.server_address[1]), APP_FRONTEND_URL="http://localhost:5173")
    def request(method, path, token=None, data=None, code=200):
        headers = {"Content-Type": "application/json"}
        if token:
            headers["Authorization"] = "Bearer " + token
        conn = http.client.HTTPConnection(LOCAL, api_port, timeout=10)
        try:
            conn.request(method, "/api/v1" + path, json.dumps(data) if data is not None else None, headers)
            response = conn.getresponse()
            raw = response.read()
            if code is None:
                return response.status
            assert response.status == code, (method, path, code, response.status)
            return json.loads(raw) if raw else None
        finally:
            conn.close()

    proc = subprocess.Popen(["java", "-jar", str(JAR)], cwd=root, env=env)
    try:
        for _ in range(150):
            if proc.poll() is not None:
                raise RuntimeError("Backend exited at startup")
            try:
                with socket.create_connection((LOCAL, api_port), timeout=0.5):
                    if request("GET", "/services"):
                        break
            except OSError:
                pass
            time.sleep(0.25)
        else:
            raise RuntimeError("Backend startup timed out")
        yield request
    finally:
        if proc.poll() is None:
            proc.terminate()
        proc.wait(15)


def customer(api, kind, number):
    person = dict(firstName="Test", lastName="User", email=f"{number}@example.test", password=PASSWORD,
                  address=dict(label="Test", street="Test 1", city="Alanya"), phone="5550000000")
    if kind == "corporate":
        person.update(companyName="Wash Test", taxNumber="1234567890")
    tokens = api("POST", "/auth/register/" + kind, data=person, code=201)
    token = tokens["accessToken"]
    vehicle = api("POST", "/users/me/vehicles", token,
                  dict(plateNumber=f"07 TST {number}", brand="Demo", model="Car", vehicleType="SEDAN"), 201)
    return token, vehicle["id"]


def booking(service, vehicle, date, start="10:00:00"):
    return dict(serviceId=service, vehicleId=vehicle, appointmentDate=date,
                appointmentTime=start, deliveryMethod="SELF_DROP")


def verify(root, db, smtp):
    def future(days):
        return (datetime.date.today() + datetime.timedelta(days=days)).isoformat()

    with app(root, db, smtp, False) as api:
        service = api("GET", "/services")[0]["id"]
        user, car = customer(api, "individual", 101)
        first = api("POST", "/appointments", user, booking(service, car, future(1)), 201)
        path = f"/appointments/my/{first['id']}"
        api("POST", path + "/pay", user, code=403)
        api("GET", "/admin/dashboard/stats", user, code=403)
        assert not smtp.messages
        print("PASS customer-only mode")

    with app(root, db, smtp, True) as api:
        admin = api("POST", "/auth/login", data=dict(email=ADMIN, password=PASSWORD))["accessToken"]
        assert api("GET", path, user)["status"] == "APPROVED"
        paid = api("POST", path + "/pay", user)
        assert paid["isPaid"] and paid["paid"]
        api("POST", path + "/pay", user, code=400)
        corp, fleet = customer(api, "corporate", 102)
        api("POST", path + "/pay", corp, code=403)
        cid = api("GET", "/users/me", corp)["id"]
        uid = api("GET", "/users/me", user)["id"]
        assert api("GET", "/admin/users", admin)["totalElements"] == 3
        print("PASS restart, ownership and demo payment")

        item = dict(name="Custom wash", price=100, vehiclePrices={"SEDAN": 150}, durationMinutes=45, available=False)
        sid = api("POST", "/admin/services", admin, item, 201)["id"]
        api("GET", f"/services/{sid}", code=404)
        api("PUT", f"/admin/services/{sid}", admin, dict(item, available=True))
        price = f"/admin/users/{cid}/prices/{sid}"
        api("PUT", f"/admin/users/{uid}/prices/{sid}", admin, dict(customPrice=75), 400)
        api("PUT", price, admin, dict(customPrice=75))
        assert api("GET", f"/services/{sid}", corp)["price"] == 75
        listed = next(s for s in api("GET", "/services", corp) if s["id"] == sid)
        assert not listed["vehiclePrices"] and listed["price"] == 75
        order = api("POST", "/appointments", corp, booking(sid, fleet, future(2)), 201)
        assert order["totalPrice"] == 75 and order["status"] == "PENDING"
        api("DELETE", price, admin, code=204)
        assert api("GET", f"/services/{sid}", corp)["vehiclePrices"]["SEDAN"] == 150
        status = f"/admin/appointments/{order['id']}/status"
        api("PATCH", status, corp, dict(status="APPROVED"), 403)
        api("PATCH", status, admin, dict(status="COMPLETED"), 400)
        api("PATCH", status, admin, dict(status="APPROVED"))
        moved = api("PATCH", f"/appointments/my/{order['id']}/reschedule", corp,
                    dict(newDate=future(2), newTime="14:00:00"))
        assert moved["status"] == "PENDING" and moved["totalPrice"] == 75
        api("PATCH", status, admin, dict(status="APPROVED"))
        assert api("PATCH", status, admin, dict(status="COMPLETED"))["isPaid"]
        api("PATCH", status, admin, dict(status="APPROVED"), 400)
        api("GET", "/admin/appointments?yearMonth=2026-30", admin, code=400)
        api("GET", "/admin/appointments?status=UNKNOWN", admin, code=400)
        assert api("GET", "/admin/appointments?status=COMPLETED&search=TST", admin)["totalElements"] == 1
        stats = api("GET", "/admin/dashboard/stats", admin)
        expected = sum(a["totalPrice"] for a in (paid, order) if a["appointmentDate"][:7] == future(0)[:7])
        assert stats["monthRevenue"] == expected
        assert any(m["To"] == ADMIN for m in smtp.messages)
        print("PASS services, company pricing, rescheduling, status, notification and revenue")

        def setting(key, value, code=200):
            api("PUT", "/admin/settings/" + key, admin, dict(settingKey=key, settingValue=value), code)

        setting("businessOpenTime", "08:15:00")
        setting("businessCloseTime", "18:00")
        setting("businessCloseTime", "07:00", 400)
        setting("concurrentSlots", "1")
        slots = f"/appointments/available-slots?date={future(3)}&serviceId={sid}"
        available = api("GET", slots)
        assert available[0]["label"] == "08:15" and not available[-1]["available"]
        api("POST", "/admin/closed-dates", admin, dict(closedDate=future(3), reason="Test"), 201)
        assert any(entry["closedDate"] == future(3) for entry in api("GET", "/admin/closed-dates"))
        assert not api("GET", slots)
        api("POST", "/appointments", user, booking(sid, car, future(3), "10:15:00"), 400)
        api("DELETE", "/admin/closed-dates/" + future(3), admin, code=204)
        barrier = threading.Barrier(2)

        def reserve(pair):
            token, vehicle = pair
            barrier.wait(timeout=5)
            return api("POST", "/appointments", token, booking(sid, vehicle, future(3), "10:15:00"), None)

        with ThreadPoolExecutor(max_workers=2) as executor:
            assert sorted(executor.map(reserve, [(user, car), (corp, fleet)])) == [201, 400]
        result = {s["label"]: s["available"] for s in api("GET", slots)}
        assert not result["09:45"] and not result["10:45"] and result["11:15"]
        extra = api("POST", "/admin/services", admin, dict(item, name="Temporary wash"), 201)
        tmp_path = f"/admin/services/{extra['id']}"
        api("PATCH", tmp_path + "/status", admin)
        api("DELETE", tmp_path, admin, code=204)
        canceled = api("POST", "/appointments", user, booking(sid, car, future(4), "09:15:00"), 201)
        api("DELETE", f"/appointments/my/{canceled['id']}", user, code=204)
        api("PATCH", f"/admin/appointments/{canceled['id']}/status", admin, dict(status="APPROVED"), 400)
        print("PASS opening hours, closed dates, duration and concurrent capacity")

        login = dict(email="101@example.test", password=PASSWORD)
        tokens = api("POST", "/auth/login", data=login)
        api("POST", "/auth/refresh-token", tokens["refreshToken"])
        api("POST", "/auth/refresh-token", tokens["accessToken"], code=401)
        api("GET", "/users/me", tokens["refreshToken"], code=401)
        api("PATCH", f"/admin/users/{uid}/status", admin)
        api("GET", "/users/me", user, code=401)
        api("POST", "/auth/login", data=login, code=401)
        api("PATCH", f"/admin/users/{uid}/status", admin)
        api("POST", "/auth/refresh-token", tokens["refreshToken"], code=401)
        old = api("POST", "/auth/login", data=login)["accessToken"]
        api("POST", "/auth/forgot-password", data=dict(email=login["email"]))
        message = smtp.messages[-1]
        assert message["To"] == login["email"]
        token = re.search(r"http://localhost:5173/reset-password\?token=([a-f0-9-]+)", message.get_content())[1]
        reset = dict(token=token, newPassword=secrets.token_hex(18))
        api("POST", "/auth/reset-password", data=reset)
        api("POST", "/auth/reset-password", data=reset, code=400)
        api("GET", "/users/me", old, code=401)
        api("POST", "/auth/login", data=dict(login, password=reset["newPassword"]))
        new_admin = "changed@example.test"
        api("PUT", "/admin/profile", admin, dict(email=new_admin, password=""))
        api("GET", "/admin/users", admin, code=401)
        api("POST", "/auth/login", data=dict(email=new_admin, password=PASSWORD))
        print("PASS account suspension, session expiry and single-use password reset via local SMTP")


if __name__ == "__main__":
    if not __debug__ or not JAR.is_file():
        raise SystemExit("Run mvn clean package first, then run Python without -O.")
    with tempfile.TemporaryDirectory() as tmp, socketserver.ThreadingTCPServer((LOCAL, 0), Inbox) as inbox:
        inbox.messages = []
        threading.Thread(target=inbox.serve_forever, daemon=True).start()
        try:
            with database(Path(tmp)) as config:
                verify(Path(tmp), config, inbox)
        finally:
            inbox.shutdown()
