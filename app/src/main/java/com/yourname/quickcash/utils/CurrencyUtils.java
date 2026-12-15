package com.yourname.quickcash.utils;

import java.util.Locale;

public class CurrencyUtils {
    public static String formatCurrency(double amount) {
        return String.format(Locale.US, "$%.2f", amount);
    }
}
