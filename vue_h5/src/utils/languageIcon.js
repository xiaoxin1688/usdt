const icons = import.meta.glob('../../../icon图标/语言图标/*.png', {
  eager: true,
  query: '?url',
  import: 'default'
})

export const languageIcon = (language) =>
  icons[`../../../icon图标/语言图标/${language}.png`] || ''
