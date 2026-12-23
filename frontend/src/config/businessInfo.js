// İletişim numarası boşsa telefon ve WhatsApp bağlantıları gösterilmez.
const phone = '';
const international = phone ? '90' + phone.replace(/\D/g, '').slice(-10) : '';
const locationName = 'Mavira Auto Spa';
const street = 'Alanya, Antalya (Demo)';
export const BUSINESS_INFO = {
    name: locationName,
    phone,
    tel: phone ? `tel:+${international}` : undefined,
    whatsapp: phone ? `https://wa.me/${international}` : undefined,
    locationName,
    street,
    address: `${locationName}, ${street}`,
    mapsUrl: 'https://www.google.com/maps/search/?api=1&query=Alanya%2C+Antalya',
};
