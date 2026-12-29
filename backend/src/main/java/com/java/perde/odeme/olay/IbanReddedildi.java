package com.java.perde.odeme.olay;

import java.math.BigDecimal;

/** Patron IBAN ödemesinin gelmediğini bildirince yayınlanır; alanCalisanId: ödemeyi sisteme giren çalışan. */
public record IbanReddedildi(
        Long dukkanId,
        Long siparisId,
        Long odemeId,
        BigDecimal tutar,
        Long alanCalisanId
) {
}
