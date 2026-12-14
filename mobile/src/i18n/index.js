// إعداد الترجمة والاتجاه RTL/LTR لتطبيق Expo — مدرسة الشطرنج
import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import { I18nManager } from 'react-native';
import ar from './ar.json';
import en from './en.json';
import fr from './fr.json';

i18n.use(initReactI18next).init({
  compatibilityJSON: 'v3',
  resources: {
    ar: { translation: ar },
    en: { translation: en },
    fr: { translation: fr }
  },
  lng: 'ar',
  fallbackLng: 'ar',
  interpolation: { escapeValue: false }
});

export function setMobileLanguage(lang) {
  const normalized = ['ar', 'en', 'fr'].includes(lang) ? lang : 'ar';
  i18n.changeLanguage(normalized);
  const shouldRtl = normalized === 'ar';
  if (I18nManager.isRTL !== shouldRtl) {
    I18nManager.allowRTL(shouldRtl);
    I18nManager.forceRTL(shouldRtl);
  }
}

export default i18n;
