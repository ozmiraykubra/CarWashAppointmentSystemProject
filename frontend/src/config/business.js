import { BUSINESS_INFO } from './businessInfo';

export const BUSINESS = {
    ...BUSINESS_INFO,
    phone: BUSINESS_INFO.phone.replace(/\D/g, ''),
    phoneFormatted: BUSINESS_INFO.phone,
    addressDetail: BUSINESS_INFO.street,
};
