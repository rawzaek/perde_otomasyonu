package com.java.perde.katalog.dto.response;

import java.math.BigDecimal;

/** Kaydedilen kumaş. */
public record KumasResponse(
        Long id,
        String kod,
        String ad,
        BigDecimal fiyat,
        Long tedarikciId,
        String tedarikciAd,
        boolean gorselVar // Fotoğrafı yüklenmiş mi
) {
}
