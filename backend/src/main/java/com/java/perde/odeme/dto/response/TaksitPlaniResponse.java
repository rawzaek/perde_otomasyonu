package com.java.perde.odeme.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Siparişin taksit planı. fiyatDegisti: plan yapıldıktan sonra siparişin ücreti değişmiş, plan güncel değil. */
public record TaksitPlaniResponse(
        Long id,
        String secenekAd,
        int taksitSayisi,
        BigDecimal vadeFarkiOrani,
        BigDecimal anapara,
        BigDecimal vadeFarki,
        boolean fiyatDegisti,
        List<TaksitResponse> taksitler
) {
}
