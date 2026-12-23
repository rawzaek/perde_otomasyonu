package com.java.perde.odeme.enums;

/** Bir taksitin durumu. Gecikme ayrıca tutulmaz, vade tarihinden hesaplanır. */
public enum TaksitDurumu {
    BEKLIYOR,
    TEYIT_BEKLIYOR, // IBAN ile ödendi, patronun teyidi bekleniyor
    ODENDI
}
