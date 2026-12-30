const marketIcons = require.context('../../../icon图标/币种', false, /\.png$/);

export function currencyIcon(coin, logo) {
  const symbol = String(coin || '').toUpperCase();
  const image = `./${symbol}.png`;
  if (marketIcons.keys().includes(image)) return marketIcons(image);
  if (!logo || /mifengcha\.oss-cn-beijing\.aliyuncs\.com|adminapi\.haiwaiym31\.top|iconeco\.oss-cn-beijing\.aliyuncs\.com/.test(logo)) {
    return `https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/${symbol.toLowerCase()}.png`;
  }
  return logo;
}
