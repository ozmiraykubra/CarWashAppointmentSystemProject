import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import toast from 'react-hot-toast';
import { appointmentAPI } from '../../api';

export function localDay(date = new Date()) {
    return [date.getFullYear(), date.getMonth() + 1, date.getDate()]
        .map(n => String(n).padStart(2, '0')).join('-');
}

export function canPay(app) {
    return app.paymentRequired && !app.paid && !app.isPaid &&
        ['APPROVED', 'PENDING'].includes(app.status);
}

export default function Reschedule({ app, onDone, onClose }) {
    const { t } = useTranslation();
    const [date, setDate] = useState('');
    const [time, setTime] = useState('');
    const [slots, setSlots] = useState([]);
    const [busy, setBusy] = useState(false);
    const [state, setState] = useState('');
    const [retry, setRetry] = useState(0);

    useEffect(() => {
        if (!date || date < localDay()) return;
        let active = true;
        setState('loading');
        appointmentAPI.getAvailableSlots(date, app.serviceId)
            .then(({ data }) => {
                if (!active) return;
                setSlots(data.filter(slot => slot.available &&
                    !(date === app.appointmentDate && slot.time.slice(0, 5) === app.appointmentTime.slice(0, 5))));
                setState('ready');
            })
            .catch(() => { if (active) setState('error'); });
        return () => { active = false; };
    }, [date, app, retry]);

    function reload() {
        setTime('');
        setSlots([]);
        setRetry(n => n + 1);
    }

    async function submit(event) {
        event.preventDefault();
        if (!time || busy || !slots.some(slot => slot.time === time)) return;
        setBusy(true);
        try {
            await appointmentAPI.reschedule(app.id, { newDate: date, newTime: time });
            toast.success(t('v1.updated'));
            onDone();
        } catch {
            toast.error(t('v1.check'));
            reload();
            setBusy(false);
        }
    }

    return (
        <form onSubmit={submit} className="mt-4 rounded-xl bg-brand-50 dark:bg-surface-800 p-4 space-y-3">
            <label className="block font-semibold">
                {t('v1.date')}
                <input className="input mt-2" type="date" min={localDay()} required
                    value={date} disabled={busy} onChange={e => {
                        setDate(e.target.value);
                        setState('');
                        reload();
                    }} />
            </label>
            <div aria-live="polite" className="flex flex-wrap gap-2">
                {state === 'loading' && t('common.loading')}
                {state === 'error' && <button type="button" className="btn-secondary" onClick={reload}>{t('v1.retry')}</button>}
                {state === 'ready' && !slots.length && t('appointment.noSlots')}
                {slots.map(slot => (
                    <button key={slot.time} type="button" disabled={busy} aria-pressed={slot.time === time}
                        className={slot.time === time ? 'btn-primary' : 'btn-secondary'}
                        onClick={() => setTime(slot.time)}>{slot.time.slice(0, 5)}</button>
                ))}
            </div>
            <div className="flex flex-wrap gap-2">
                <button disabled={!time || busy} className="btn-primary">{t(busy ? 'common.saving' : 'common.save')}</button>
                <button disabled={busy} type="button" className="btn-ghost" onClick={onClose}>{t('common.cancel')}</button>
            </div>
        </form>
    );
}
