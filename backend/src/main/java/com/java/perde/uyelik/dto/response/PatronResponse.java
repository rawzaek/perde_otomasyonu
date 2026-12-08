package com.java.perde.uyelik.dto.response;

/** Kayıt cevabı: oluşan patron ve dükkanı. Şifre ve hash bilerek yok. */
public record PatronResponse(
        Long id,
        String ad,
        String soyad,
        String telefon,
        String eposta,
        Long dukkanId,
        String dukkanAd
) {
}
