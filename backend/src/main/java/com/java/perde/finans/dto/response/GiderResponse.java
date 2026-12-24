package com.java.perde.finans.dto.response;

import com.java.perde.finans.enums.GiderKategorisi;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Kaydedilen gider. */
public record GiderResponse(
        Long id,
        GiderKategorisi kategori,
        BigDecimal tutar,
        LocalDate tarih,
        String aciklama
) {
}
