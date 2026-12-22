import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { useTheme } from '../../contexts/ThemeContext';
import { useTranslation } from 'react-i18next';
import { Mail, Lock, Loader2, ArrowRight, Sun, Moon, Languages } from 'lucide-react';
import { BUSINESS_INFO } from '../../config/businessInfo';
import BrandLogo from '../../components/BrandLogo';
import { VERSION1_ENABLED } from '../../config/features';
import BusinessContact from '../../components/BusinessContact';

export default function LoginPage() {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [isLoading, setIsLoading] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');
    const { login } = useAuth();
    const { isDark, toggle } = useTheme();
    const { t, i18n } = useTranslation();

    const toggleLanguage = () => {
        const newLang = i18n.language === 'tr' ? 'en' : 'tr';
        i18n.changeLanguage(newLang);
        localStorage.setItem('lang', newLang);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!email || !password) return;

        setIsLoading(true);
        setErrorMessage('');
        try {
            await login(email, password);
        } catch (error) {
            // Fallback for UI if toast is missed
            const msg = error.code === 'VERSION1_DISABLED'
                ? t('auth.version0CustomerOnly')
                : error.response?.data?.message || 'Giriş yapılamadı. E-posta veya şifrenizi kontrol edin.';
            setErrorMessage(msg);
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="min-h-[100dvh] flex bg-surface-50 dark:bg-surface-950 font-sans relative">

            {/* Controls Container */}
            <div className="absolute top-4 right-4 flex gap-2 z-50">
                {/* Language Toggle */}
                <button
                    onClick={toggleLanguage}
                    className="flex items-center gap-1.5 px-3 py-2 rounded-full bg-white dark:bg-surface-800 shadow-sm border border-surface-200 dark:border-surface-700 text-sm font-bold text-surface-600 dark:text-surface-300 hover:bg-surface-50 dark:hover:bg-surface-700 transition"
                >
                    <Languages className="w-4 h-4 text-brand-600" />
                    {i18n.language.toUpperCase()}
                </button>

                {/* Theme Toggle Button */}
                <button
                    onClick={toggle}
                    className="p-2 rounded-full bg-white dark:bg-surface-800 shadow-sm border border-surface-200 dark:border-surface-700 text-surface-600 dark:text-surface-300 hover:bg-surface-50 dark:hover:bg-surface-700 transition"
                >
                    {isDark ? <Sun className="w-5 h-5" /> : <Moon className="w-5 h-5" />}
                </button>
            </div>

            {/* Left Side — Form */}
            <div className="flex-1 flex flex-col justify-center min-w-0 px-4 sm:px-7 pt-16 pb-8 lg:py-12 lg:flex-none lg:w-[44%] lg:max-w-[620px] lg:px-10 border-r border-surface-200 dark:border-surface-800 bg-white dark:bg-surface-900 z-10">
                <div className="mx-auto w-full max-w-sm animate-slide-up">

                    {/* Header */}
                    <div className="mb-10 text-center lg:text-left">
                        <BrandLogo className="lg:hidden mb-4" />
                        <BrandLogo iconOnly className="hidden lg:block w-20 h-20 -ml-1 mb-3" />
                        <h2 className="text-3xl font-bold tracking-tight text-surface-900 dark:text-white">
                            {t('auth.welcome')}
                        </h2>
                        <p className="mt-2 text-sm text-surface-500 dark:text-surface-400">
                            {t('auth.loginSubtitle')}
                        </p>
                    </div>

                    {errorMessage && (
                        <div className="mb-6 p-4 rounded-xl bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 text-sm text-red-600 dark:text-red-400">
                            {errorMessage}
                        </div>
                    )}

                    <form onSubmit={handleSubmit} className="space-y-5">
                        <div>
                            <label className="label" htmlFor="email">{t('auth.email')}</label>
                            <div className="relative">
                                <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none">
                                    <Mail className="h-5 w-5 text-surface-400" />
                                </div>
                                <input
                                    id="email"
                                    type="email"
                                    required
                                    className="input pl-11"
                                    placeholder="ornek@mail.com"
                                    value={email}
                                    onChange={(e) => setEmail(e.target.value)}
                                />
                            </div>
                        </div>

                        <div>
                            <label className="label" htmlFor="password">{t('auth.password')}</label>
                            <div className="relative">
                                <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none">
                                    <Lock className="h-5 w-5 text-surface-400" />
                                </div>
                                <input
                                    id="password"
                                    type="password"
                                    required
                                    className="input pl-11"
                                    placeholder="••••••••"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                />
                            </div>
                            {VERSION1_ENABLED && <div className="text-right mt-1.5">
                                <Link to="/forgot-password" className="text-xs font-medium text-brand-600 dark:text-brand-400 hover:text-brand-500 transition-colors">
                                    {t('auth.forgotPassword')}
                                </Link>
                            </div>}
                        </div>

                        <button
                            type="submit"
                            disabled={isLoading || !email || !password}
                            className="btn-primary w-full py-3 text-base shadow-lg shadow-brand-500/25 mt-2"
                        >
                            {isLoading ? <Loader2 className="w-5 h-5 animate-spin" /> : t('auth.login')}
                            {!isLoading && <ArrowRight className="w-5 h-5 ml-1" />}
                        </button>
                    </form>

                    <p className="mt-8 text-center text-sm text-surface-500">
                        {t('auth.noAccount')}{' '}
                        <Link to="/register" className="font-semibold text-brand-600 dark:text-brand-400 hover:text-brand-500 transition-colors">
                            {t('auth.registerNow')}
                        </Link>
                    </p>
                </div>
                <div className="mt-9 mx-auto w-full max-w-[570px] lg:hidden">
                    <BusinessContact />
                </div>
            </div>

            <div className="hidden lg:flex flex-1 relative overflow-hidden justify-center items-center px-8 pt-16 pb-12"
                style={{ background: 'radial-gradient(ellipse at 48% 8%, #153e6b 0%, transparent 62%), linear-gradient(155deg, #102b56, #061323 80%)' }}>
                <svg aria-hidden="true" className="absolute inset-0 w-full h-full pointer-events-none" viewBox="0 0 900 800" preserveAspectRatio="none" fill="none">
                    <defs>
                        <linearGradient id="wave" x1="0" y1="0" x2="1" y2="0">
                            <stop stopColor="#3cafff" stopOpacity=".22"/>
                            <stop offset=".5" stopColor="#3cafff" stopOpacity="0"/>
                            <stop offset="1" stopColor="#39e2d4" stopOpacity=".19"/>
                        </linearGradient>
                    </defs>
                    {Array.from({ length: 13 }, (_, i) =>
                        <path key={i} stroke="url(#wave)" strokeWidth="1"
                            d={`M-40 ${390 + i*15} C200 ${620 + i*10} 580 ${675 + i*4} 940 ${245 + 18*i}`} />
                    )}
                </svg>
                <div className="relative flex flex-col items-center text-center gap-[clamp(24px,5vh,56px)] w-full">
                    <BrandLogo hero />
                    <div>
                        <h3 className="text-[clamp(38px,3.6vw,52px)] font-bold text-white tracking-tight leading-[1.12]">
                            {t('contact.headline')}<br />
                            <span className="text-[#ffc85a]">{t('contact.highlight')}</span>
                        </h3>
                        <p className="text-slate-200 mt-5 max-w-[450px] text-[17px] leading-relaxed mx-auto">
                            {t('contact.intro', { name: BUSINESS_INFO.name })}
                        </p>
                    </div>
                    <BusinessContact />
                </div>
            </div>
        </div>
    );
}
