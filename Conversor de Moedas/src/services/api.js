const BASE_URL = 'https://open.er-api.com/v6/latest';

/**
 * Fetches live exchange rates for the given base currency.
 * @param {string} baseCurrency - Three-letter currency code (e.g. 'USD').
 * @returns {Promise<{ baseCode: string, rates: Record<string, number>, lastUpdated: string }>}
 */
export async function fetchExchangeRates(baseCurrency) {
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), 10000);

  try {
    const response = await fetch(`${BASE_URL}/${baseCurrency}`, {
      signal: controller.signal,
      headers: { Accept: 'application/json' },
    });

    if (!response.ok) {
      throw new Error(`Erro do servidor: HTTP ${response.status}`);
    }

    const data = await response.json();
    if (data.result !== 'success' || !data.rates) {
      throw new Error('Não foi possível obter as cotações da API.');
    }

    return {
      baseCode: data.base_code || baseCurrency,
      rates: data.rates,
      lastUpdated: data.time_last_update_utc || '',
    };
  } catch (error) {
    if (error.name === 'AbortError') {
      throw new Error('Tempo limite excedido ao buscar cotação.');
    }
    throw error;
  } finally {
    clearTimeout(timeoutId);
  }
}
