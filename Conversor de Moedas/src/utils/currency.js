/**
 * Keeps only digits and at most one decimal separator ('.' or ',').
 */
export function sanitizeDecimalInput(input) {
  let result = '';
  let hasSeparator = false;

  for (const ch of input) {
    if (ch >= '0' && ch <= '9') {
      result += ch;
    } else if ((ch === '.' || ch === ',') && !hasSeparator) {
      if (result.length === 0) {
        result += '0';
      }
      result += ch;
      hasSeparator = true;
    }
  }

  return result;
}

/**
 * Parses a numeric string accepting '.' or ',' as decimal separator.
 */
export function parseAmount(raw) {
  if (typeof raw !== 'string') return null;
  const cleaned = raw.trim().replace(',', '.');
  if (!cleaned) return null;
  const parsed = Number(cleaned);
  return Number.isFinite(parsed) && parsed >= 0 ? parsed : null;
}

/**
 * Converts an amount using the provided exchange rate.
 */
export function convertCurrency(amount, rate) {
  return amount * rate;
}

/**
 * Formats a monetary value in pt-BR style with the currency symbol.
 */
export function formatCurrency(amount, currency) {
  const decimals = currency.code === 'JPY' ? 0 : 2;
  const formatted = amount.toLocaleString('pt-BR', {
    minimumFractionDigits: decimals,
    maximumFractionDigits: decimals,
  });
  return `${currency.symbol} ${formatted}`;
}

/**
 * Formats an exchange rate with 4 decimal places.
 */
export function formatRate(rate) {
  return rate.toLocaleString('pt-BR', {
    minimumFractionDigits: 4,
    maximumFractionDigits: 4,
  });
}
