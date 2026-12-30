const languageCodes = {
  en: 'en',
  ja: 'ja',
  ko: 'ko',
  vi: 'vi',
  th: 'th',
  tw: 'tw',
  zh: 'zh',
  es: 'es',
  pt: 'pt'
}

export const languageIcon = (language) =>
  languageCodes[language] ? `/resource/language-icons/${languageCodes[language]}.svg` : ''
