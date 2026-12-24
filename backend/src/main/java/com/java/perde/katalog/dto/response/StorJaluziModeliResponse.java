package com.java.perde.katalog.dto.response;

import java.math.BigDecimal;

/** Kaydedilen stor/jaluzi modeli. */
public record StorJaluziModeliResponse(
        Long id,
        String kod,
        String ad,
        BigDecimal fiyat,
        Long tedarikciId,
        String tedarikciAd,
        Long urunTuruId,
        String urunTuruAd,
        boolean gorselVar // Fotoğrafı yüklenmiş mi
) {
}
