package id.kickoff.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class FormatRupiah {

    private static final NumberFormat FORMAT =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private FormatRupiah() {
    }

    public static String format(BigDecimal angka) {
        FORMAT.setMaximumFractionDigits(0);
        FORMAT.setMinimumFractionDigits(0);

        return FORMAT.format(angka);
    }
}