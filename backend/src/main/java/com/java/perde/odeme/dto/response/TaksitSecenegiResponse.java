package com.java.perde.odeme.dto.response;

import java.math.BigDecimal;

/** Taksit seçeneği. */
public record TaksitSecenegiResponse(
        Long id,
        String ad,
        int taksitSayisi,
        BigDecimal vadeFarkiOrani,
        boolean aktif
) {
}
