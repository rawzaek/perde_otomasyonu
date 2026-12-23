package com.java.perde.katalog.dto.response;

import java.math.BigDecimal;

/** Kaydedilen korniş modeli. */
public record KornisModeliResponse(
        Long id,
        String kod,
        String ad,
        BigDecimal fiyat,
        Long tedarikciId,
        String tedarikciAd,
        boolean gorselVar // Fotoğrafı yüklenmiş mi
) {
}
