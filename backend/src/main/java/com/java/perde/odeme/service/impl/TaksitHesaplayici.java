package com.java.perde.odeme.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Taksit tutarlarını hesaplar. Veritabanı kullanmaz. */
final class TaksitHesaplayici {

    private static final BigDecimal YUZ = new BigDecimal("100");

    private TaksitHesaplayici() {
    }

    // tutarın yüzdesi, kuruşa yuvarlanmış (ör. 1000 TL'nin %30'u = 300.00)
    static BigDecimal yuzde(BigDecimal tutar, BigDecimal oran) {
        return tutar.multiply(oran).divide(YUZ, 2, RoundingMode.HALF_UP);
    }

    // Tutarı eşit taksitlere böler. Kuruş farkı son taksite eklenir: 100 / 3 -> 33.33, 33.33, 33.34
    static List<BigDecimal> bol(BigDecimal tutar, int taksitSayisi) {
        BigDecimal taksit = tutar.divide(BigDecimal.valueOf(taksitSayisi), 2, RoundingMode.DOWN);
        if (taksit.signum() == 0) {
            throw new IsKuraliException("Tutar bu kadar taksite bölünemeyecek kadar küçük");
        }
        List<BigDecimal> taksitler = new ArrayList<>();
        for (int i = 1; i < taksitSayisi; i++) {
            taksitler.add(taksit);
        }
        taksitler.add(tutar.subtract(taksit.multiply(BigDecimal.valueOf(taksitSayisi - 1))));
        return taksitler;
    }

}
