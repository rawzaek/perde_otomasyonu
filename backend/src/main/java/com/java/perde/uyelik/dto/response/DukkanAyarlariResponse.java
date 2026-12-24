package com.java.perde.uyelik.dto.response;

import java.math.BigDecimal;

/** Dükkanın güncel ayarları. */
public record DukkanAyarlariResponse(
        Long id,
        String ad,
        String telefon,
        String adres,
        BigDecimal kaporaOrani,
        String iban,
        String ibanSahibi
) {
}
