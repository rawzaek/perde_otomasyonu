package com.java.perde.uretim.dto.response;

import com.java.perde.katalog.enums.HesapBirimi;

import java.math.BigDecimal;

/** Terzinin fiyat listesindeki bir iş. */
public record TerziFiyatKalemiResponse(
        Long id,
        String ad,
        BigDecimal birimFiyat,
        HesapBirimi hesapBirimi
) {
}
