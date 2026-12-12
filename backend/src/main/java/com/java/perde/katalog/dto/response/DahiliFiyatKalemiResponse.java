package com.java.perde.katalog.dto.response;

import com.java.perde.katalog.enums.HesapBirimi;

import java.math.BigDecimal;

/** Kaydedilen dahili fiyat kalemi. */
public record DahiliFiyatKalemiResponse(
        Long id,
        String ad,
        BigDecimal birimFiyat,
        HesapBirimi hesapBirimi
) {
}
