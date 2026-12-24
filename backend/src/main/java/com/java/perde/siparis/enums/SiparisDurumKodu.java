package com.java.perde.siparis.enums;

/**
 * Siparişin sipariş düzeyindeki durumu. Veritabanına adı yazılır (EnumType.STRING).
 * Yeni değer eklenince veritabanındaki siparis_durum_check kısıtı elle güncellenmelidir (ddl-auto bunu yapmaz).
 * Not: 3. kartta State deseni için SiparisDurumu arayüzü yazılacak; çakışmasın diye bu enum'un adı "Kodu" ile biter.
 */
public enum SiparisDurumKodu {
    TALEP_ALINDI,
    OLCU_BEKLIYOR,
    ONAY_BEKLIYOR,
    HAZIRLANIYOR,               // Müşteri onayladı, ürün üretimde
    MONTAJ_BEKLIYOR,            // Hazır, eve gidilip takılacak
    DUKKANDAN_TESLIM_BEKLIYOR,  // Hazır, müşteri dükkandan alacak
    TESLIM_EDILDI,
    IPTAL_EDILDI
}
