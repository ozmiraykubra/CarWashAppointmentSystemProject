import { useTranslation } from 'react-i18next';
import { ArrowUpRight, MapPin, MessageCircle, Phone } from 'lucide-react';
import { BUSINESS_INFO as info } from '../config/businessInfo';

const newTab = { target: '_blank', rel: 'noopener noreferrer' };

export default function BusinessContact({ compact = false }) {
    const { t } = useTranslation();
    if (compact) {
        return (
            <footer className="px-4 py-3 bg-surface-50 dark:bg-surface-800/50 text-[11px] text-surface-600 dark:text-surface-300 text-center border-t border-surface-200 dark:border-surface-800">
                <p className="font-semibold mb-1">{info.name}</p>
                {info.phone && <div className="flex items-center justify-center gap-4 mb-1.5">
                    <a href={info.tel} className="flex items-center gap-1 hover:underline"><Phone size={13}/>{info.phone}</a>
                    <a href={info.whatsapp} {...newTab} className="flex items-center gap-1 hover:underline">
                        <MessageCircle size={13} className="text-emerald-500"/>{t('contact.whatsapp')}
                    </a>
                </div>}
                <a href={info.mapsUrl} {...newTab} className="block leading-snug hover:underline">{info.address}</a>
            </footer>
        );
    }

    const link = "group flex items-center gap-3 min-w-0 text-left hover:text-cyan-200 transition-colors rounded-lg focus-visible:outline-cyan-300";
    const icon = "w-10 h-10 shrink-0 flex items-center justify-center rounded-full";
    return (
        <section className="w-full max-w-[570px] text-left bg-[#10213d] lg:bg-[#10213d]/80 border border-white/15 rounded-2xl px-5 sm:px-7 py-5 text-white shadow-xl shadow-black/10">
            <h4 className="font-semibold text-[17px] mb-4">{t('contact.title')}</h4>
            {info.phone && <div className="grid gap-4 min-[540px]:grid-cols-2">
                <a href={info.tel} className={link}>
                    <span className={`${icon} bg-sky-400/15 text-sky-300`}><Phone size={19} /></span>
                    <span>
                        <span className="block text-xs text-slate-300 mb-0.5">{t('contact.phone')}</span>
                        <span className="text-[15px] font-semibold whitespace-nowrap">{info.phone}</span>
                    </span>
                </a>
                <a href={info.whatsapp} {...newTab} className={link}>
                    <span className={`${icon} bg-emerald-400/15 text-emerald-300`}><MessageCircle size={20} /></span>
                    <span>
                        <span className="block text-xs text-slate-300 mb-0.5">{t('contact.whatsapp')}</span>
                        <span className="text-[15px] font-semibold whitespace-nowrap">{info.phone}</span>
                    </span>
                </a>
            </div>}
            <div className="border-t border-white/15 mt-4 pt-4">
                <a href={info.mapsUrl} {...newTab} className={link}>
                    <span className={`${icon} bg-sky-400/15 text-sky-300`}><MapPin size={20} /></span>
                    <span className="flex-1 text-sm leading-relaxed">
                        <span className="block font-medium [text-wrap:balance]">{info.locationName}</span>
                        <span className="block text-slate-300 text-[13px] [text-wrap:balance]">{info.street}</span>
                    </span>
                    <ArrowUpRight size={17} className="text-sky-300 shrink-0 hidden sm:block" />
                </a>
            </div>
        </section>
    );
}
