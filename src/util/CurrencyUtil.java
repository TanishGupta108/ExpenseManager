package util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utility class for monetary calculations and currency formatting.
 *
 * In commercial banking and financial applications, primitive types (float/double)
 * are never used because binary floating-point representation causes round-off
 * errors (IEEE-754). BigDecimal guarantees exact decimal arithmetic.
 */
public final class CurrencyUtil {

    private static final DecimalFormat CURRENCY_FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("en", "IN"));
        symbols.setCurrencySymbol("₹");
        CURRENCY_FORMAT = new DecimalFormat("₹#,##,##0.00", symbols);
    }

    private CurrencyUtil() {
    }

    /**
     * Formats a BigDecimal into an Indian Rupee string (e.g. ₹12,345.50).
     */
    public static synchronized String format(BigDecimal amount) {
        if (amount == null) {
            return "₹0.00";
        }
        return CURRENCY_FORMAT.format(amount.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Overload for double if needed.
     */
    public static String format(double amount) {
        return format(BigDecimal.valueOf(amount));
    }
}
