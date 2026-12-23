package com.java.perde.odeme.dto.response;

import com.java.perde.odeme.enums.TaksitDurumu;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Planın bir taksiti. gecikti: vadesi geçmiş ve henüz ödenmemiş. */
public record TaksitResponse(
        Long id,
        int taksitNo,
        BigDecimal tutar,
        LocalDate vadeTarihi,
        TaksitDurumu durum,
        boolean gecikti
) {
}
