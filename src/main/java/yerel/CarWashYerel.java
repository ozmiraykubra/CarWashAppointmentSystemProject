package yerel;

import com.carwash.api.CarwashBackendApplication;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.Console;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.SpringApplication;

/** Mavira deneme sürümü için ayrı bir PostgreSQL kümesi ve yerel arayüz başlatır. */
public final class CarWashYerel {
    private static final String SITE="http://localhost:3001/";
    private static final String ADMIN="admin@mavira.test";
    private static final String URL="jdbc:postgresql://127.0.0.1:";
    private static final String MARKER="mavira-demo-local-1";
    private static final SecureRandom RNG=new SecureRandom();
    private static final Console UI=System.console();
    private static final Map<String,byte[]> FILES=new java.util.concurrent.ConcurrentHashMap<>();
    private static int port;
    private static String base;
    private record Login(String app) {}
    private static void say(String s){UI.printf("%s%n",s);}
    private static final class Stop extends RuntimeException {Stop(String text){super(text);}}
    private static byte[] random(int size){byte[] b=new byte[size];RNG.nextBytes(b);return b;}
    private static String enc(byte[] data){return Base64.getEncoder().encodeToString(data);}
    // PostgreSQL SCRAM-SHA-256. Yeni rolün açık parolası SQL komutlarına girmez.
    private static String verifier(String value)throws Exception{
        byte[] salt=random(16);
        var spec=new PBEKeySpec(value.toCharArray(),salt,32768,256);
        byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        spec.clearPassword();
        var mac=Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key,"HmacSHA256"));
        Arrays.fill(key,(byte)0);
        byte[] stored=MessageDigest.getInstance("SHA-256").digest(mac.doFinal("Client Key".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
        byte[] server=mac.doFinal("Server Key".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        return "SCRAM-SHA-256$32768:"+enc(salt)+"$"+enc(stored)+":"+enc(server);
    }
    private static Connection connect(String db,String user,String password)throws SQLException{
        return DriverManager.getConnection(base+db+"?connectTimeout=5&loginTimeout=10&ApplicationName=CarWashYerel",user,password);
    }
    private static String scalar(Connection con,String sql)throws SQLException{
        try(var s=con.createStatement();var rs=s.executeQuery(sql)){return rs.next()?rs.getString(1):null;}
    }
    private static final boolean WINDOWS = System.getProperty("os.name").startsWith("Windows");
    private static final String SU="cw_manager";
    private static Path home,bin;
    private static boolean owned;
    private static String pgTool(String name){return bin.resolve(name+(WINDOWS?".exe":"")).toString();}
    private static ProcessBuilder local(String... args){
        var pb=new ProcessBuilder(args).directory(home.toFile());
        pb.environment().keySet().removeIf(k->k.toUpperCase(Locale.ROOT).startsWith("PG"));
        return pb;
    }
    private static int utility(String... args)throws Exception{
        var log=home.resolve("baslatma.log").toFile();
        Process proc=local(args).redirectErrorStream(true)
            .redirectOutput(ProcessBuilder.Redirect.appendTo(log)).start();
        return proc.waitFor();
    }
    private static boolean active()throws Exception{
        return utility(pgTool("pg_ctl"),"status","-D","veri")==0;
    }
    private static synchronized void stopDatabase(){
        if(!owned)return;
        try{
            int result=utility(pgTool("pg_ctl"),"stop","-D","veri","-w","-t","25","-m","fast");
            if(result==0)owned=false;
        }catch(Exception ignored){}
    }
    private static Path binaries(){
        if(!WINDOWS) {
            String pg=System.getenv("MAVIRA_PG_BIN");
            if(pg==null || pg.isBlank())throw new Stop("PostgreSQL 18 bin klasörünü MAVIRA_PG_BIN ile belirt.");
            return Path.of(pg).toAbsolutePath();
        }
        var dirs = new ArrayList<Path>();
        String pf=System.getenv().getOrDefault("ProgramFiles","C:\\Program Files");
        dirs.add(Path.of(pf,"PostgreSQL","18","bin"));
        dirs.add(Path.of("C:\\Program Files\\PostgreSQL\\18\\bin"));
        for(String d:System.getenv().getOrDefault("PATH","").split(";")){
            try{
                Path path=Path.of(d.replace("\"",""));
                if(path.isAbsolute() && path.getParent()!=null && path.getParent().endsWith("18"))dirs.add(path);
            }catch(Exception ignored){}
        }
        for(Path path:dirs){
            if(Files.isRegularFile(path.resolve("initdb.exe")) && Files.isRegularFile(path.resolve("pg_ctl.exe")) && Files.isRegularFile(path.resolve("postgres.exe")))return path;
        }
        throw new Stop("PostgreSQL 18 program klasörü bulunamadı. Kurulu olduğu bin klasörünü kontrol et.");
    }
    // İki rastgele sır yalnızca bu uygulamanın yeni kümesine aittir.
    // Windows'ta CurrentUser DPAPI kullanılır. Komut satırına parola yazılmaz.
    private static byte[] userProtection(byte[] input,boolean encrypt)throws Exception{
        if(!WINDOWS)return input;
        var exe=Path.of(System.getenv("SystemRoot"),"System32","WindowsPowerShell","v1.0","powershell.exe");
        String command="$ErrorActionPreference='Stop'; Add-Type -AssemblyName System.Security; "
              +"$b=[Convert]::FromBase64String([Console]::ReadLine()); "
              +"$r=[System.Security.Cryptography.ProtectedData]::"+(encrypt?"Protect":"Unprotect")
              +"($b,$null,[System.Security.Cryptography.DataProtectionScope]::CurrentUser); "
              +"[Console]::WriteLine([Convert]::ToBase64String($r))";
        var p=new ProcessBuilder(exe.toString(),"-NoLogo","-NoProfile","-NonInteractive","-Command",command)
            .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try(var out=p.getOutputStream()){
            out.write((enc(input)+"\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        }
        String line=new String(p.getInputStream().readAllBytes(),java.nio.charset.StandardCharsets.US_ASCII).trim();
        if(p.waitFor()!=0||line.isEmpty())throw new Stop("Windows kullanıcı anahtarı açılamadı. İlk kullandığın Windows hesabıyla tekrar dene.");
        return Base64.getDecoder().decode(line);
    }
    private static byte[] keys()throws Exception{
        Path key=home.resolve(WINDOWS?"carwash.dpapi":"test.key");
        if(!Files.exists(key)){
            if(Files.exists(home.resolve("veri")))throw new Stop("CarWash verileri var fakat bağlantı anahtarı eksik. Eski veriler korunuyor.");
            byte[] generated=random(64);
            byte[] protectedKey=userProtection(generated,true);
            if(!MessageDigest.isEqual(generated,userProtection(protectedKey,false)))throw new Stop("Yerel anahtar doğrulanamadı.");
            Files.write(key,protectedKey,java.nio.file.StandardOpenOption.CREATE_NEW);
            return generated;
        }
        byte[] result=userProtection(Files.readAllBytes(key),false);
        if(result.length!=64)throw new Stop("Kayıtlı anahtar okunamadı. Veri klasörünü silme.");
        return result;
    }
    private static void startDatabase(String master)throws Exception{
        Path data=home.resolve("veri");
        if(!Files.exists(data)){
            verifyFree(port);
            say("İlk açılış • Sana özel CarWash veritabanı hazırlanıyor…");
            Path tmp=Files.createTempFile(home,"cw-init-",".tmp");
            try{
                Files.writeString(tmp,master+"\n");
                int result=utility(pgTool("initdb"),"-D","veri","-U",SU,"--pwfile="+tmp.getFileName(),
                    "--auth=scram-sha-256","--locale=C","--encoding=UTF8");
                if(result!=0)throw new Stop("Yeni PostgreSQL veritabanı hazırlanamadı. baslatma.log dosyasını kontrol et.");
            }finally{Files.deleteIfExists(tmp);}
            String cfg="\n# CarWash private PostgreSQL 18\nlisten_addresses = '127.0.0.1'\nport = "+port+
              "\nunix_socket_directories = ''\nshared_buffers = '32MB'\nmax_connections = 32\n";
            Files.writeString(data.resolve("postgresql.conf"),cfg,java.nio.file.StandardOpenOption.APPEND);
            Files.writeString(home.resolve("CarWash.instance"),"mavira-demo-pg18-v1");
        }
        if(!Files.isRegularFile(home.resolve("CarWash.instance")) ||
           !Files.readString(home.resolve("CarWash.instance")).equals("mavira-demo-pg18-v1") ||
           !Files.readString(data.resolve("PG_VERSION")).trim().equals("18"))
            throw new Stop("Klasörde tanınmayan bir kurulum bulundu. Verilere dokunulmadı.");
        if(!active()){
            verifyFree(port);
            if(utility(pgTool("pg_ctl"),"start","-D","veri","-l","postgres.log","-w","-t","60","-o","-h 127.0.0.1 -p 55432")!=0)
                throw new Stop("Yerel CarWash sunucusu açılamadı. postgres.log ve baslatma.log dosyalarını kontrol et.");
        }
        owned=true;
        Runtime.getRuntime().addShutdownHook(new Thread(CarWashYerel::stopDatabase));
    }
    private static Login privateLogin()throws Exception{
        bin=binaries();
        home=Path.of(WINDOWS?System.getenv("LOCALAPPDATA"):System.getProperty("user.home"),"MaviraDemo","pg18-v1").toAbsolutePath();
        Files.createDirectories(home);
        if(!WINDOWS)Files.setPosixFilePermissions(home,java.nio.file.attribute.PosixFilePermissions.fromString("rwx------"));
        port=55432;
        base=URL+port+"/";
        say("CarWash verileri  "+home);
        say("Ayrı PostgreSQL bağlantısı  127.0.0.1  /  55432");
        lockChannel=java.nio.channels.FileChannel.open(home.resolve("run.lock"),
            java.nio.file.StandardOpenOption.CREATE,java.nio.file.StandardOpenOption.WRITE);
        lock=lockChannel.tryLock();
        if(lock==null)throw new Stop("CarWash zaten açık. Diğer pencereye dön.");
        byte[] material=keys();
        String master=enc(Arrays.copyOfRange(material,0,32));
        String app=enc(Arrays.copyOfRange(material,32,64));
        Arrays.fill(material,(byte)0);
        startDatabase(master);
        try(Connection adminConn=connect("postgres",SU,master);var stmt=adminConn.createStatement()){
            if(!"55432".equals(scalar(adminConn,"SHOW port")))throw new Stop("Özel bağlantı doğrulanamadı.");
            if(scalar(adminConn,"SELECT 1 FROM pg_roles WHERE rolname='carwash_app'")==null)
                stmt.execute("CREATE ROLE carwash_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION PASSWORD '"+verifier(app)+"'");
            if(scalar(adminConn,"SELECT 1 FROM pg_database WHERE datname='carwash_db'")==null)
                stmt.execute("CREATE DATABASE carwash_db OWNER carwash_app");
            String owner=scalar(adminConn,"SELECT pg_get_userbyid(datdba) FROM pg_database WHERE datname='carwash_db'");
            if(!"carwash_app".equals(owner))throw new Stop("carwash_db sahipliği eşleşmiyor. Mevcut veriler korundu.");
            String note=scalar(adminConn,"SELECT shobj_description(oid,'pg_database') FROM pg_database WHERE datname='carwash_db'");
            if(note==null)stmt.execute("COMMENT ON DATABASE carwash_db IS '"+MARKER+"'");
            else if(!MARKER.equals(note))throw new Stop("CarWash veritabanı etiketi değişmiş.");
        }
        say("CarWash veritabanı hazır.");
        return new Login(app);
    }
    private static String localAdmin(String app) throws SQLException {
        try(Connection c=connect("carwash_db","carwash_app",app)){
            if(scalar(c,"SELECT to_regclass('public.users')") == null)return null;
            String email=scalar(c,"SELECT email FROM public.users WHERE role='ADMIN' AND is_active ORDER BY id LIMIT 1");
            if(email==null && scalar(c,"SELECT 1 FROM public.users LIMIT 1")!=null)
                throw new Stop("Etkin yönetici bulunamadı. Mevcut veriler korundu.");
            return email;
        }
    }
    private static String choosePassword() {
        say("İlk kurulum. Site yöneticisi için yeni bir deneme şifresi belirle.");
        say("PostgreSQL parolası gerekmez. Yazdığın şifre ekranda görünmez.");
        while(true){
            char[] first=UI.readPassword("Yeni site şifresi (en az 8 karakter): ");
            if(first==null)throw new Stop("Kurulum iptal edildi.");
            try{
                if(first.length<8 || new String(first).isBlank() ||
                   new String(first).getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72){
                    say("En az 8 karakter ve en fazla 72 bayt kullan."); continue;
                }
                char[] second=UI.readPassword("Şifreyi tekrar yaz: ");
                if(second==null)throw new Stop("Kurulum iptal edildi.");
                try { if(Arrays.equals(first,second))return new String(first); }
                finally { Arrays.fill(second,(char)0); }
                say("Şifreler eşleşmedi. Lütfen tekrar dene.");
            }finally{Arrays.fill(first,(char)0);}
        }
    }
    private static java.nio.channels.FileChannel lockChannel;
    private static java.nio.channels.FileLock lock;
    private static void staticSite(HttpExchange x)throws IOException{
        try{
            String method=x.getRequestMethod();
            if(!method.equals("GET") && !method.equals("HEAD")){x.sendResponseHeaders(405,-1);return;}
            String path=x.getRequestURI().getPath();
            if(!path.startsWith("/assets/"))path="/index.html";
            if(!path.matches("/(index\\.html|assets/[A-Za-z0-9._-]+)")){x.sendResponseHeaders(404,-1);return;}
            byte[] data=FILES.get(path);
            if(data==null){
                try(var in=CarWashYerel.class.getResourceAsStream("/arayuz"+path)){
                    if(in==null){x.sendResponseHeaders(404,-1);return;}
                    data=in.readAllBytes();FILES.put(path,data);
                }
            }
            var h=x.getResponseHeaders();
            h.set("X-Content-Type-Options","nosniff");
            h.set("Cache-Control","no-store");
            h.set("Content-Type",path.endsWith(".html")?"text/html; charset=UTF-8":path.endsWith(".css")?"text/css; charset=UTF-8":path.endsWith(".js")?"text/javascript; charset=UTF-8":path.endsWith(".png")?"image/png":"application/octet-stream");
            x.sendResponseHeaders(200,method.equals("HEAD")?-1:data.length);
            if(method.equals("GET"))x.getResponseBody().write(data);
        }finally{x.close();}
    }
    private static void verifyFree(int number){
        try(ServerSocket s=new ServerSocket()){s.bind(new InetSocketAddress("127.0.0.1",number));}
        catch(IOException problem){throw new Stop(number+" portu kullanımda. Daha önce açtığın CarWash penceresini kontrol et.");}
    }
    private static void run()throws Exception{
        say("\n  Mavira Auto Spa   /   Yerel deneme\n");
        verifyFree(3001);verifyFree(8080);
        Class.forName("org.postgresql.Driver");
        Login creds=privateLogin();
        String current=localAdmin(creds.app());
        say("Backend ve arayüz açılıyor. Bu pencereyi açık tut.");
        System.setProperty("spring.config.location","classpath:/application.properties");
        System.setProperty("spring.datasource.url",base+"carwash_db");
        System.setProperty("spring.datasource.username","carwash_app");
        System.setProperty("spring.datasource.password",creds.app());
        System.setProperty("app.admin.email",current==null?ADMIN:current);
        System.setProperty("app.admin.password",current==null?choosePassword():enc(random(32)));
        System.setProperty("application.jwt.secret",enc(random(32)));
        System.setProperty("server.address","127.0.0.1");
        System.setProperty("server.port","8080");
        System.setProperty("server.servlet.context-path","/api/v1");
        System.setProperty("spring.mail.host","127.0.0.1");
        System.setProperty("spring.mail.port","1");
        System.setProperty("spring.jpa.hibernate.ddl-auto","update");
        var appContext=SpringApplication.run(CarwashBackendApplication.class);
        System.clearProperty("app.admin.password");
        if(current==null)current=localAdmin(creds.app());
        if(current==null)throw new Stop("Yönetici hesabı oluşturulamadı.");
        var client=HttpClient.newHttpClient();
        var response=client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:8080/api/v1/services")).timeout(java.time.Duration.ofSeconds(12)).build(),HttpResponse.BodyHandlers.ofString());
        if(response.statusCode()!=200)throw new Stop("Hizmetler yüklenemedi. API durum kodu "+response.statusCode());
        var web=HttpServer.create(new InetSocketAddress("127.0.0.1",3001),0);
        web.createContext("/",CarWashYerel::staticSite);
        web.start();
        say("\nHAZIR  →  "+SITE);
        say("Giriş hesabı  "+current);
        say("Siteye giriş yap. Uygulamayı kapatmak için bu pencereye dönerek Enter'a bas.");
        if(System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows")){
            try{new ProcessBuilder("cmd.exe","/d","/c","start","",SITE).start();}
            catch(IOException e){say("Tarayıcıda yukarıdaki adresi aç.");}
        }
        UI.readLine();
        web.stop(0);
        appContext.close();
    }
    public static void main(String[] args){
        if(UI==null){System.err.println("MAVIRA_AC.cmd dosyasini ac.");System.exit(2);}
        try{run();System.exit(0);}
        catch(Stop e){say(e.getMessage());}
        catch(SQLException e){say("PostgreSQL işlemi tamamlanamadı. Hata kodu "+e.getSQLState()+". Port ve kullanıcı izinlerini kontrol et.");}
        catch(IOException ex){say("Dosya veya program açılamadı. "+ex.getMessage());}
        catch(Exception ex){say("Başlatma başarısız. Hata türü "+ex.getClass().getSimpleName()+".");}
        System.exit(1);
    }
}
