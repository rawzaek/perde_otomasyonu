package com.java.perde.katalog.dto.response;

/** Kâr kuralı kaydının sonucu: yeni oluştuysa controller 201, güncellendiyse 200 döner. */
public record KarKuraliKayitSonucu(
        KarKuraliResponse kural,
        boolean yeniOlusturuldu
) {
}
