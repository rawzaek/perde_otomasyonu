package com.java.perde.odeme.enums;

/** Nakit ve kart doğrudan ONAYLANDI olur; IBAN önce TEYIT_BEKLIYOR, patron karar verince ONAYLANDI ya da REDDEDILDI. */
public enum OdemeDurumu {
    TEYIT_BEKLIYOR,
    ONAYLANDI,
    REDDEDILDI
}
