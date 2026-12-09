package com.java.perde.katalog.dto.response;

import com.java.perde.katalog.enums.KarBirimi;

import java.math.BigDecimal;

/** Kaydedilen kâr kuralı. */
public record KarKuraliResponse(
        Long id,
        Long urunTuruId,
        String urunTuruAd,
        KarBirimi birim,
        BigDecimal tutar
) {
}
