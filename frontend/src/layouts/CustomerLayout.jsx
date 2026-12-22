import { useState } from 'react';
import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useTheme } from '../contexts/ThemeContext';
import BrandLogo from '../components/BrandLogo';
import BusinessContact from '../components/BusinessContact';
import { useTranslation } from 'react-i18next';
import {
    LayoutDashboard,
    CalendarPlus,
    CalendarDays,
    Car,
    MapPin,
    UserCircle,
    LogOut,
    Menu,
    X,
    Sun,
    Moon,
} from 'lucide-react';
const navItems = [
    { to: '/dashboard', labelKey: 'nav.dashboard', icon: LayoutDashboard, exact: true },
    { to: '/appointments/new', labelKey: 'nav.newAppointment', icon: CalendarPlus, exact: true },
    { to: '/appointments', labelKey: 'nav.appointments', icon: CalendarDays, exact: true },
    { to: '/vehicles', labelKey: 'nav.vehicles', icon: Car, exact: true },
    { to: '/addresses', labelKey: 'nav.addresses', icon: MapPin, exact: true },
    { to: '/profile', labelKey: 'nav.profile', icon: UserCircle, exact: true },
];

export default function CustomerLayout() {
    const [sidebarOpen, setSidebarOpen] = useState(false);
    const { user, logout } = useAuth();
    const { isDark, toggle } = useTheme();
    const { t, i18n } = useTranslation();

    const toggleLang = () => {
        const newLang = i18n.language === 'tr' ? 'en' : 'tr';
        i18n.changeLanguage(newLang);
        localStorage.setItem('lang', newLang);
    };

    const linkClasses = ({ isActive }) =>
        `flex items-center gap-3 px-4 py-2.5 rounded-xl text-sm font-medium transition-all duration-150 ${isActive
            ? 'bg-brand-600 text-white shadow-md shadow-brand-600/25'
            : 'text-surface-600 dark:text-surface-400 hover:bg-surface-100 dark:hover:bg-surface-800'
        }`;

    return (
        <div className="min-h-screen flex bg-surface-50 dark:bg-surface-950">
            {/* ── Sidebar Overlay (mobile) ── */}
            {sidebarOpen && (
                <div
                    className="fixed inset-0 bg-black/50 backdrop-blur-sm z-40 lg:hidden"
                    onClick={() => setSidebarOpen(false)}
                />
            )}

            {/* ── Sidebar ── */}
            <aside
                className={`fixed top-0 left-0 z-50 h-screen w-72 flex flex-col
          bg-white dark:bg-surface-900 border-r border-surface-200 dark:border-surface-800
          transform transition-transform duration-300 ease-in-out
          ${sidebarOpen ? 'translate-x-0' : '-translate-x-full'}
          lg:translate-x-0 lg:static lg:z-0`}
            >
                {/* Logo */}
                <div className="flex items-center gap-3 px-6 py-5 border-b border-surface-200 dark:border-surface-800">
                    <h1><BrandLogo /></h1>
                    <button
                        onClick={() => setSidebarOpen(false)}
                        className="ml-auto lg:hidden btn-ghost p-1.5"
                    >
                        <X className="w-5 h-5" />
                    </button>
                </div>

                {/* Nav */}
                <nav className="flex-1 px-4 py-4 space-y-1 overflow-y-auto">
                    {navItems.map(({ to, labelKey, icon: Icon, exact }) => (
                        <NavLink
                            key={to}
                            to={to}
                            end={exact}
                            className={linkClasses}
                            onClick={() => setSidebarOpen(false)}
                        >
                            <Icon className="w-5 h-5 flex-shrink-0" />
                            {t(labelKey)}
                        </NavLink>
                    ))}
                </nav>

                {/* User Info + Logout */}
                <div className="px-4 py-4 border-t border-surface-200 dark:border-surface-800 space-y-3">
                    <div className="flex items-center gap-3 px-3">
                        <div className="w-9 h-9 rounded-full bg-gradient-to-br from-brand-400 to-brand-600 flex items-center justify-center text-white font-semibold text-sm">
                            {user?.firstName?.charAt(0)}{user?.lastName?.charAt(0)}
                        </div>
                        <div className="flex-1 min-w-0">
                            <p className="text-sm font-medium text-surface-900 dark:text-white truncate">
                                {user?.firstName} {user?.lastName}
                            </p>
                            <p className="text-xs text-surface-400 truncate">{user?.email}</p>
                        </div>
                        <div className="flex gap-1">
                            <button
                                onClick={toggleLang}
                                className="btn-ghost p-1.5 text-xs font-bold text-brand-600"
                                title={t('language.switch')}
                            >
                                {i18n.language === 'tr' ? 'EN' : 'TR'}
                            </button>
                            <button onClick={toggle} className="btn-ghost p-2" title="Tema değiştir">
                                {isDark ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
                            </button>
                        </div>
                    </div>
                    <button
                        onClick={logout}
                        className="w-full flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium
              text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20 transition-colors"
                    >
                        <LogOut className="w-4 h-4" />
                        {t('nav.logout')}
                    </button>
                </div>

                <BusinessContact compact />
            </aside>

            {/* ── Main Content ── */}
            <main className="flex-1 min-h-screen flex flex-col">
                {/* Top bar (mobile) */}
                <header className="lg:hidden sticky top-0 z-30 bg-white/80 dark:bg-surface-900/80 backdrop-blur-xl border-b border-surface-200 dark:border-surface-800">
                    <div className="flex items-center gap-3 px-4 py-3">
                        <button onClick={() => setSidebarOpen(true)} className="btn-ghost p-2">
                            <Menu className="w-5 h-5" />
                        </button>
                        <div className="flex items-center gap-2">
                            <BrandLogo />
                        </div>
                    </div>
                </header>

                {/* Page Content */}
                <div className="flex-1 p-4 lg:p-8 max-w-7xl w-full mx-auto animate-fade-in">
                    <Outlet />
                </div>
            </main>
        </div>
    );
}
