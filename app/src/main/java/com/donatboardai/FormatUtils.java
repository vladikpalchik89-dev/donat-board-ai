package com.donatboardai;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class FormatUtils {

    private static final BigDecimal MAX_RUBLES = BigDecimal.valueOf(100_000_000L);

    private FormatUtils() {
    }

    public static String normalizeNickname(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().replaceAll("\\s+", " ");
    }

    /** Принимает рубли (например, "250" или "250,50") и возвращает копейки. */
    public static long parseRublesToKopecks(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Пустая сумма");
        }
        String value = raw.trim().replace(',', '.').replace(" ", "");
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Пустая сумма");
        }
        BigDecimal rubles = new BigDecimal(value);
        if (rubles.signum() <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля");
        }
        if (rubles.scale() > 2) {
            throw new IllegalArgumentException("Не более двух знаков после запятой");
        }
        if (rubles.compareTo(MAX_RUBLES) > 0) {
            throw new IllegalArgumentException("Слишком большая сумма");
        }
        return rubles.movePointRight(2).longValueExact();
    }

    public static String formatRubles(long kopecks) {
        return BigDecimal.valueOf(kopecks, 2).toPlainString() + " ₽";
    }

    public static String formatDateTime(long millis) {
        SimpleDateFormat format = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault());
        return format.format(new Date(millis));
    }
}
