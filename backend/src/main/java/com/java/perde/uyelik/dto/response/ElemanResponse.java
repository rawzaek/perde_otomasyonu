package com.java.perde.uyelik.dto.response;

import com.java.perde.uyelik.enums.Yetki;

import java.util.Set;

/** Katılma cevabı: oluşan eleman, dükkanı ve koddan gelen yetkileri. Şifre ve hash bilerek yok. */
public record ElemanResponse(
        Long id,
        String ad,
        String soyad,
        String telefon,
        String eposta,
        Long dukkanId,
        String dukkanAd,
        Set<Yetki> yetkiler
) {
}
