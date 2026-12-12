package com.java.perde.katalog.dto.response;

import com.java.perde.katalog.enums.UrunAilesi;

/** Kaydedilen ürün türü. */
public record UrunTuruResponse(
        Long id,
        String ad,
        UrunAilesi aile
) {
}
