package com.java.perde.uyelik.dto.response;

/** Terzi kayıt cevabı. Şifre ve hash bilerek yok. */
public record TerziResponse(
        Long id,
        String ad,
        String soyad,
        String telefon,
        String eposta
) {
}
