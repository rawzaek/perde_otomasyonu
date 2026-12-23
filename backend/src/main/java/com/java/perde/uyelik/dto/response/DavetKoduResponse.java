package com.java.perde.uyelik.dto.response;

import com.java.perde.uyelik.enums.DavetDurumu;
import com.java.perde.uyelik.enums.DavetTuru;
import com.java.perde.uyelik.enums.Yetki;

import java.time.Instant;
import java.util.Set;

/** Üretilen davet kodu: patronun kişiye vereceği kod ve son kullanma zamanı. */
public record DavetKoduResponse(
        Long id,
        String kod,
        DavetTuru tur,
        Set<Yetki> yetkiler,
        Instant gecerlilikBitisi,
        DavetDurumu durum
) {
}
