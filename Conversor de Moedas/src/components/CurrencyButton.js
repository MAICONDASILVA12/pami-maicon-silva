import React from 'react';
import { StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import { colors } from '../constants/colors';

export function CurrencyButton({ label, currency, onPress }) {
  return (
    <View style={styles.wrapper}>
      <Text style={styles.label}>{label}</Text>
      <TouchableOpacity
        style={styles.button}
        onPress={onPress}
        activeOpacity={0.75}
      >
        <View style={styles.leftContent}>
          <Text style={styles.flag}>{currency.flag}</Text>
          <View style={styles.textContainer}>
            <Text style={styles.code}>{currency.code}</Text>
            <Text style={styles.name} numberOfLines={1} ellipsizeMode="tail">
              {currency.name}
            </Text>
          </View>
        </View>
        <Text style={styles.chevron}>▾</Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  wrapper: {
    gap: 6,
  },
  label: {
    color: colors.textSecondary,
    fontSize: 12,
    fontWeight: '600',
  },
  button: {
    backgroundColor: colors.background,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 14,
    paddingHorizontal: 10,
    paddingVertical: 12,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: 4,
  },
  leftContent: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  flag: {
    fontSize: 22,
  },
  textContainer: {
    flex: 1,
  },
  code: {
    color: colors.text,
    fontSize: 15,
    fontWeight: '700',
  },
  name: {
    color: colors.textSecondary,
    fontSize: 12,
  },
  chevron: {
    color: colors.primary,
    fontSize: 16,
    fontWeight: '700',
  },
});