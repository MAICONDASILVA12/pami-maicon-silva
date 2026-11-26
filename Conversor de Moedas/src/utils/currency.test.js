import test from 'node:test';
import assert from 'node:assert/strict';
import {
  convertCurrency,
  formatCurrency,
  parseAmount,
  sanitizeDecimalInput,
} from './currency.js';

test('parseAmount handles comma and dot decimals', () => {
  assert.equal(parseAmount('10,5'), 10.5);
  assert.equal(parseAmount('10.5'), 10.5);
  assert.equal(parseAmount(''), null);
  assert.equal(parseAmount('abc'), null);
});

test('sanitizeDecimalInput keeps valid decimal numbers', () => {
  assert.equal(sanitizeDecimalInput('12a,3.4'), '12,34');
  assert.equal(sanitizeDecimalInput(',5'), '0,5');
});

test('convertCurrency multiplies amount by rate', () => {
  assert.equal(convertCurrency(10, 5.5), 55);
});

test('formatCurrency formats BRL and JPY properly', () => {
  const brl = { code: 'BRL', symbol: 'R$' };
  const jpy = { code: 'JPY', symbol: '¥' };
  assert.equal(formatCurrency(55, brl), 'R$ 55,00');
  assert.equal(formatCurrency(1500, jpy), '¥ 1.500');
});
