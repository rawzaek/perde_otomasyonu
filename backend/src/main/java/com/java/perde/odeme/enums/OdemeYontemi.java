package com.java.perde.odeme.enums;

/** Müşterinin nasıl ödediği. */
public enum OdemeYontemi {
    NAKIT,
    KART,
    IBAN // Havale/EFT: patron paranın geldiğini teyit edene kadar borçtan düşmez
}
