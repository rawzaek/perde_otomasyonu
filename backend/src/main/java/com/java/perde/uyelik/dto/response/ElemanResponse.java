package com.java.perde.uyelik.dto.response;

import com.java.perde.uyelik.enums.Yetki;

import java.util.Set;

/** Eleman bilgisi: dükkanı, yetkileri ve giriş izni (aktif). Katılma cevabında ve patronun listesinde kullanılır. Şifre ve hash bilerek yok. */
public record ElemanResponse(
        Long id,
        String ad,
        String soyad,
        String telefon,
        String eposta,
        Long dukkanId,
        String dukkanAd,
        Set<Yetki> yetkiler,
        boolean aktif
) {
}
