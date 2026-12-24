package com.java.perde.ortak.zaman;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

/** Dükkanın saat dilimine göre bugünün tarihi. Sunucu başka bir ülkede çalışsa da gün ve ay doğru hesaplanır. */
public final class Tarih {

    private static final ZoneId TURKIYE = ZoneId.of("Europe/Istanbul");

    private Tarih() {
    }

    public static LocalDate bugun() {
        return LocalDate.now(TURKIYE);
    }

    public static YearMonth buAy() {
        return YearMonth.now(TURKIYE);
    }

}
