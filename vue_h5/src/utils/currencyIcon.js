const marketIcons = import.meta.glob('../../../icon图标/币种/*.png', {
  eager: true,
  query: '?url',
  import: 'default'
})

export const currencyIcon = (coin, logo) => {
  const symbol = String(coin || '').toUpperCase()
  if (symbol === 'BTC') return `/resource/svg/${window.__theme || 'light'}/btc.svg`
  const local = marketIcons[`../../../icon图标/币种/${symbol}.png`]
  if (local) return local
  if (!logo || /mifengcha\.oss-cn-beijing\.aliyuncs\.com|adminapi\.haiwaiym31\.top|iconeco\.oss-cn-beijing\.aliyuncs\.com/.test(logo)) {
    return `https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/${symbol.toLowerCase()}.png`
  }
  return logo
}
