// i18n bootstrap: the English text is bundled, so init is synchronous and the first render already has it.

import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import { en } from './locales/en';

void i18n.use(initReactI18next).init({
  resources: { en },
  lng: 'en',
  fallbackLng: 'en',
  ns: ['common'],
  defaultNS: 'common',
  interpolation: { escapeValue: false }, // React already escapes
  initAsync: false,
});

export { i18n };
