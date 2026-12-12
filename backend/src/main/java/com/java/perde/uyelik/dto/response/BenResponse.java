package com.java.perde.uyelik.dto.response;

import java.util.List;

/**
 * Giriş yapan kişinin bilgileri. Arayüz menüde neyi göstereceğine rol ve yetkilere bakarak karar verir.
 * rol: PATRON, ELEMAN ya da TERZI. Terzinin dükkanı yoktur (boş). Patronun yetki listesi boştur: patron her şeyi yapabilir.
 */
public record BenResponse(
        Long id,
        String ad,
        String soyad,
        String eposta,
        String rol,
        Long dukkanId,
        String dukkanAd,
        List<String> yetkiler
) {
}
