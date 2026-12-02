import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import { getLocales } from 'expo-localization';
import hi from './hi.json';
import en from './en.json';

// Hindi is the default; English if the device prefers it.
const deviceLang = getLocales()[0]?.languageCode;

i18n.use(initReactI18next).init({
  resources: { hi: { translation: hi }, en: { translation: en } },
  lng: deviceLang === 'en' ? 'en' : 'hi',
  fallbackLng: 'hi',
  interpolation: { escapeValue: false },
});

export default i18n;
