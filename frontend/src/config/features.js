// Varsayılan teslim sürümü: Version 0. Version 1 için backend ve frontend bayrakları birlikte açılır.
export const VERSION1_ENABLED = import.meta.env.VITE_APP_VERSION1_ENABLED === 'true';

// Version 0'da admin yazma işlemleri, ödeme, yeniden planlama ve şifre sıfırlama kapalıdır.
export function isVersion1Request(url = '', method = 'get') {
    const path = url.split('?')[0];
    const verb = method.toUpperCase();
    if (path === '/admin/closed-dates' && verb === 'GET') return false;
    return /^\/admin(?:\/|$)/.test(path)
        || /^\/auth\/(forgot-password|reset-password)\/?$/.test(path)
        || /^\/appointments\/my\/[^/]+\/(pay|reschedule)\/?$/.test(path);
}
