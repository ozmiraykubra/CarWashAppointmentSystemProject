import mark from '../assets/mavira.png';
import { BUSINESS_INFO } from '../config/businessInfo';
import './BrandLogo.css';

function GoldMark({ className, alt = '' }) {
    return (
        <span className={`mavira-mark ${className}`} style={{ '--mavira-shape': `url("${mark}")` }}>
            <img src={mark} alt={alt} className="block w-full h-full object-contain" />
        </span>
    );
}

export default function BrandLogo({ hero = false, iconOnly = false, className = '' }) {
    if (iconOnly) return <GoldMark alt={BUSINESS_INFO.name} className={className} />;
    const [name, ...category] = BUSINESS_INFO.name.split(' ');
    return (
        <span role="img" aria-label={BUSINESS_INFO.name}
            className={`inline-flex items-center leading-none ${hero ? 'gap-4 text-white text-[46px]' : 'gap-2 text-surface-900 dark:text-white text-[21px]'} ${className}`}>
            <GoldMark className={hero
                ? 'mavira-mark--hero w-[2.95em] h-[2.95em] -my-[0.225em] -ml-[0.12em]'
                : 'w-[2.5em] h-[2.5em] -ml-[0.12em]'} />
            <span aria-hidden="true" className="flex flex-col gap-[0.19em]" lang="en">
                <span className="font-extrabold tracking-[0.09em] -mr-[0.09em]">{name.toUpperCase()}</span>
                <span className={`flex items-center gap-[0.8em] text-[0.31em] font-semibold ${hero ? 'text-[#ffda83]' : 'text-[#81540c] dark:text-[#ffda83]'}`}>
                    <span className="flex-1 h-px bg-current opacity-70" />
                    <span className="tracking-[0.4em] -mr-[0.4em]">{category.join(' ').toUpperCase()}</span>
                    <span className="flex-1 h-px bg-current opacity-70" />
                </span>
            </span>
        </span>
    );
}
