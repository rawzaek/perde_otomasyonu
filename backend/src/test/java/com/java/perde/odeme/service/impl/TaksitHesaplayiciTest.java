package com.java.perde.odeme.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Spring ve veritabanı gerekmez: hesaplar düz Java olarak denenir. */
class TaksitHesaplayiciTest {

    @Test
    void yuzdeKurusaYuvarlanir() {
        assertEquals(new BigDecimal("300.00"), TaksitHesaplayici.yuzde(new BigDecimal("1000"), new BigDecimal("30")));
        assertEquals(new BigDecimal("33.34"), TaksitHesaplayici.yuzde(new BigDecimal("333.35"), new BigDecimal("10")));
    }

    @Test
    void kurusFarkiSonTaksiteEklenir() {
        assertEquals(List.of(new BigDecimal("33.33"), new BigDecimal("33.33"), new BigDecimal("33.34")),
                TaksitHesaplayici.bol(new BigDecimal("100.00"), 3));
    }

    @Test
    void taksitlerinToplamiTutaraEsittir() {
        BigDecimal tutar = new BigDecimal("4321.07");
        for (int sayi = 2; sayi <= 36; sayi++) {
            BigDecimal toplam = TaksitHesaplayici.bol(tutar, sayi).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            assertEquals(tutar, toplam);
        }
    }

    @Test
    void cokKucukTutarBolunemez() {
        assertThrows(IsKuraliException.class, () -> TaksitHesaplayici.bol(new BigDecimal("0.05"), 6));
    }

}
