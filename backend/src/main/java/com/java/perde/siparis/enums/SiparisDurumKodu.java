package com.java.perde.siparis.enums;

/**
 * Siparişin sipariş düzeyindeki durumu. Veritabanına adı yazılır (EnumType.STRING).
 * Şimdilik dört durum var; aradaki durumlar (üretimde, teslime hazır vb.) sonraki sprintte eklenecek.
 * Not: 3. kartta State deseni için SiparisDurumu arayüzü yazılacak; çakışmasın diye bu enum'un adı "Kodu" ile biter.
 */
public enum SiparisDurumKodu {
    TALEP_ALINDI,
    OLCU_BEKLIYOR,
    ONAY_BEKLIYOR,
    TESLIM_EDILDI
}
