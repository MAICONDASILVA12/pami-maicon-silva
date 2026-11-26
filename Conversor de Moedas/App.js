import React, { useCallback, useEffect, useRef, useState } from 'react';
import { StatusBar } from 'expo-status-bar';
import {
  ActivityIndicator,
  Keyboard,
  KeyboardAvoidingView,
  Platform,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from 'react-native';
import { CurrencyButton } from './src/components/CurrencyButton';
import { CurrencyPickerModal } from './src/components/CurrencyPickerModal';
import { colors } from './src/constants/colors';
import { currencies } from './src/constants/currencies';
import { fetchExchangeRates } from './src/services/api';
import {
  convertCurrency,
  formatCurrency,
  formatRate,
  parseAmount,
  sanitizeDecimalInput,
} from './src/utils/currency';

export default function App() {
  const [amountInput, setAmountInput] = useState('1');
  const [fromCurrency, setFromCurrency] = useState(currencies[0]); // USD
  const [toCurrency, setToCurrency] = useState(currencies[1]); // BRL
  const [convertedAmount, setConvertedAmount] = useState(null);
  const [exchangeRate, setExchangeRate] = useState(null);
  const [lastUpdated, setLastUpdated] = useState('');
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState(null);
  const [pickerTarget, setPickerTarget] = useState(null); // 'from' | 'to' | null

  const ratesCacheRef = useRef({});

  const runConversion = useCallback(
    async ({
      rawAmount = amountInput,
      from = fromCurrency,
      to = toCurrency,
      forceRefresh = false,
    } = {}) => {
      const parsed = parseAmount(rawAmount);
      if (parsed === null) {
        setConvertedAmount(null);
        setErrorMessage('Digite um valor numérico válido.');
        return;
      }

      if (from.code === to.code) {
        setConvertedAmount(parsed);
        setExchangeRate(1);
        setErrorMessage(null);
        return;
      }

      const cached = !forceRefresh ? ratesCacheRef.current[from.code] : null;
      if (cached) {
        const rate = cached.rates[to.code];
        if (rate != null) {
          setConvertedAmount(convertCurrency(parsed, rate));
          setExchangeRate(rate);
          setLastUpdated(cached.lastUpdated);
          setErrorMessage(null);
          return;
        }
      }

      setLoading(true);
      setErrorMessage(null);
      try {
        const data = await fetchExchangeRates(from.code);
        ratesCacheRef.current[from.code] = data;

        const rate = data.rates[to.code];
        if (rate == null) {
          throw new Error(`Cotação indisponível para ${to.code}.`);
        }

        setConvertedAmount(convertCurrency(parsed, rate));
        setExchangeRate(rate);
        setLastUpdated(data.lastUpdated);
      } catch (err) {
        setErrorMessage(
          err.message || 'Não foi possível obter a cotação. Verifique sua conexão.'
        );
      } finally {
        setLoading(false);
      }
    },
    [amountInput, fromCurrency, toCurrency]
  );

  useEffect(() => {
    runConversion({ forceRefresh: false });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleAmountChange = (text) => {
    const cleaned = sanitizeDecimalInput(text);
    setAmountInput(cleaned);
    setErrorMessage(null);

    const parsed = parseAmount(cleaned);
    if (parsed === null) {
      setConvertedAmount(null);
      return;
    }

    if (fromCurrency.code === toCurrency.code) {
      setConvertedAmount(parsed);
      setExchangeRate(1);
      return;
    }

    const cached = ratesCacheRef.current[fromCurrency.code];
    const rate = cached?.rates?.[toCurrency.code];
    if (rate != null) {
      setConvertedAmount(convertCurrency(parsed, rate));
      setExchangeRate(rate);
    }
  };

  const handleSelectCurrency = (currency) => {
    if (pickerTarget === 'from') {
      setFromCurrency(currency);
      runConversion({ from: currency, to: toCurrency, forceRefresh: false });
    } else if (pickerTarget === 'to') {
      setToCurrency(currency);
      runConversion({ from: fromCurrency, to: currency, forceRefresh: false });
    }
  };

  const handleSwap = () => {
    const nextFrom = toCurrency;
    const nextTo = fromCurrency;
    setFromCurrency(nextFrom);
    setToCurrency(nextTo);
    runConversion({ from: nextFrom, to: nextTo, forceRefresh: false });
  };

  const parsedInput = parseAmount(amountInput) ?? 0;

  return (
    <SafeAreaView style={styles.safeArea}>
      <StatusBar style="light" />
      <KeyboardAvoidingView
        style={styles.flex}
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      >
        <ScrollView
          contentContainerStyle={styles.container}
          keyboardShouldPersistTaps="handled"
        >
          {/* Header */}
          <View style={styles.header}>
            <View>
              <Text style={styles.title}>Conversor de Moedas</Text>
              <Text style={styles.subtitle}>
                Cotações atualizadas em tempo real
              </Text>
            </View>

            <TouchableOpacity
              style={styles.refreshButton}
              onPress={() => runConversion({ forceRefresh: true })}
              disabled={loading}
              activeOpacity={0.8}
            >
              <Text style={styles.refreshIcon}>↻</Text>
            </TouchableOpacity>
          </View>

          {/* Main Card */}
          <View style={styles.card}>
            <View style={styles.inputGroup}>
              <Text style={styles.inputLabel}>VALOR PARA CONVERSÃO</Text>
              <View style={styles.inputWrapper}>
                <Text style={styles.inputPrefix}>{fromCurrency.symbol}</Text>
                <TextInput
                  style={styles.input}
                  value={amountInput}
                  onChangeText={handleAmountChange}
                  keyboardType="decimal-pad"
                  placeholder="0,00"
                  placeholderTextColor={colors.textSecondary}
                  returnKeyType="done"
                  onSubmitEditing={() => {
                    Keyboard.dismiss();
                    runConversion({ forceRefresh: false });
                  }}
                />
              </View>
            </View>

            {/* Seletores lado a lado com botão de troca centralizado */}
            <View style={styles.selectorsRow}>
              <View style={styles.selectorCol}>
                <CurrencyButton
                  label="De:"
                  currency={fromCurrency}
                  onPress={() => setPickerTarget('from')}
                />
              </View>

              <TouchableOpacity
                style={styles.swapButton}
                onPress={handleSwap}
                activeOpacity={0.85}
              >
                <Text style={styles.swapIcon}>⇄</Text>
              </TouchableOpacity>

              <View style={styles.selectorCol}>
                <CurrencyButton
                  label="Para:"
                  currency={toCurrency}
                  onPress={() => setPickerTarget('to')}
                />
              </View>
            </View>

            <TouchableOpacity
              style={[
                styles.convertButton,
                loading && styles.convertButtonDisabled,
              ]}
              onPress={() => {
                Keyboard.dismiss();
                runConversion({ forceRefresh: true });
              }}
              disabled={loading}
              activeOpacity={0.85}
            >
              {loading ? (
                <View style={styles.loadingRow}>
                  <ActivityIndicator color="#09090B" size="small" />
                  <Text style={styles.convertButtonText}>Convertendo...</Text>
                </View>
              ) : (
                <Text style={styles.convertButtonText}>Converter Agora</Text>
              )}
            </TouchableOpacity>
          </View>

          {/* Error Banner */}
          {errorMessage && (
            <View style={styles.errorCard}>
              <Text style={styles.errorText}>{errorMessage}</Text>
              <TouchableOpacity
                onPress={() => runConversion({ forceRefresh: true })}
              >
                <Text style={styles.retryText}>Tentar</Text>
              </TouchableOpacity>
            </View>
          )}

          {/* Result Card */}
          {convertedAmount !== null && (
            <View style={styles.resultCard}>
              <Text style={styles.resultLabel}>RESULTADO ESTIMADO</Text>
              <Text style={styles.resultSource}>
                {formatCurrency(parsedInput, fromCurrency)} ({fromCurrency.code}) =
              </Text>
              <Text
                style={styles.resultValue}
                numberOfLines={1}
                adjustsFontSizeToFit
              >
                {formatCurrency(convertedAmount, toCurrency)}
              </Text>

              {exchangeRate !== null && (
                <View style={styles.rateDivider}>
                  <Text style={styles.rateText}>
                    Taxa comercial: 1 {fromCurrency.code} ={' '}
                    {formatRate(exchangeRate)} {toCurrency.code}
                  </Text>
                </View>
              )}

              {!!lastUpdated && (
                <Text style={styles.updatedText}>
                  Atualizado em: {lastUpdated}
                </Text>
              )}
            </View>
          )}

          {/* Rodapé de identificação */}
          <View style={styles.footer}>
            <Text style={styles.footerText}>
              Desenvolvido por Maicon da Silva • Turma B
            </Text>
            <Text style={styles.footerSubtext}>Etec Camargo Aranha</Text>
          </View>
        </ScrollView>
      </KeyboardAvoidingView>

      <CurrencyPickerModal
        visible={pickerTarget !== null}
        title={
          pickerTarget === 'from'
            ? 'Selecionar moeda de origem'
            : 'Selecionar moeda de destino'
        }
        selectedCode={
          pickerTarget === 'from' ? fromCurrency.code : toCurrency.code
        }
        onSelect={handleSelectCurrency}
        onClose={() => setPickerTarget(null)}
      />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  flex: {
    flex: 1,
  },
  safeArea: {
    flex: 1,
    backgroundColor: colors.background,
  },
  container: {
    flexGrow: 1,
    paddingHorizontal: 20,
    paddingTop: Platform.OS === 'android' ? 44 : 20,
    paddingBottom: 28,
    gap: 20,
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  title: {
    color: colors.text,
    fontSize: 26,
    fontWeight: '700',
    letterSpacing: 0.3,
  },
  subtitle: {
    color: colors.textSecondary,
    fontSize: 13,
    marginTop: 4,
  },
  refreshButton: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: colors.cardBackground,
    borderWidth: 1,
    borderColor: colors.border,
    alignItems: 'center',
    justifyContent: 'center',
  },
  refreshIcon: {
    color: colors.primary,
    fontSize: 22,
    fontWeight: '700',
  },
  card: {
    backgroundColor: colors.cardBackground,
    borderRadius: 22,
    borderWidth: 1,
    borderColor: colors.border,
    padding: 20,
    gap: 18,
  },
  inputGroup: {
    gap: 8,
  },
  inputLabel: {
    color: colors.textSecondary,
    fontSize: 11,
    fontWeight: '700',
    letterSpacing: 1,
  },
  inputWrapper: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: colors.background,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 14,
    paddingHorizontal: 14,
    height: 56,
  },
  inputPrefix: {
    color: colors.primary,
    fontSize: 20,
    fontWeight: '700',
    marginRight: 8,
  },
  input: {
    flex: 1,
    color: colors.text,
    fontSize: 20,
    fontWeight: '600',
  },
  selectorsRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: 8,
  },
  selectorCol: {
    flex: 1,
  },
  swapButton: {
    width: 42,
    height: 42,
    borderRadius: 21,
    backgroundColor: colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
    marginTop: 14,
  },
  swapIcon: {
    color: '#09090B',
    fontSize: 19,
    fontWeight: '800',
  },
  convertButton: {
    backgroundColor: colors.primary,
    height: 54,
    borderRadius: 14,
    alignItems: 'center',
    justifyContent: 'center',
  },
  convertButtonDisabled: {
    opacity: 0.75,
  },
  loadingRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  convertButtonText: {
    color: '#09090B',
    fontSize: 16,
    fontWeight: '700',
    letterSpacing: 0.3,
  },
  errorCard: {
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    borderWidth: 1,
    borderColor: 'rgba(239, 68, 68, 0.3)',
    borderRadius: 14,
    padding: 16,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: 12,
  },
  errorText: {
    color: colors.error,
    fontSize: 14,
    flex: 1,
  },
  retryText: {
    color: colors.text,
    fontWeight: '700',
    fontSize: 14,
  },
  resultCard: {
    backgroundColor: colors.cardBackground,
    borderRadius: 22,
    borderWidth: 1,
    borderColor: colors.border,
    padding: 20,
    gap: 8,
  },
  resultLabel: {
    color: colors.textSecondary,
    fontSize: 11,
    fontWeight: '700',
    letterSpacing: 1,
  },
  resultSource: {
    color: colors.textSecondary,
    fontSize: 14,
  },
  resultValue: {
    color: colors.secondary,
    fontSize: 36,
    fontWeight: '700',
    marginVertical: 2,
  },
  rateDivider: {
    borderTopWidth: 1,
    borderTopColor: colors.border,
    paddingTop: 12,
    marginTop: 4,
  },
  rateText: {
    color: colors.text,
    fontSize: 14,
  },
  updatedText: {
    color: colors.textSecondary,
    fontSize: 12,
  },
  footer: {
    marginTop: 'auto',
    alignItems: 'center',
    paddingTop: 12,
    gap: 2,
  },
  footerText: {
    color: colors.textSecondary,
    fontSize: 12,
    fontWeight: '600',
  },
  footerSubtext: {
    color: colors.primary,
    fontSize: 11,
    fontWeight: '600',
    letterSpacing: 0.5,
  },
});