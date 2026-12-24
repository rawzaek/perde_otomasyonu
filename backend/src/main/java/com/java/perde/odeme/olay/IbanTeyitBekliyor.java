package com.java.perde.odeme.olay;

import java.math.BigDecimal;

/** IBAN ile ödeme kaydedilince yayınlanır: patronun hesabını kontrol edip teyit vermesi gerekir. */
public record IbanTeyitBekliyor(
        Long dukkanId,
        Long siparisId,
        Long odemeId,
        BigDecimal tutar
) {
}
