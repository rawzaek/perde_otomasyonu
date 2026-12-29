package com.java.perde.siparis.dto.response;

import com.java.perde.siparis.enums.SahaIsiTuru;

import java.time.Instant;

/** Ölçü ya da montaj işi: randevu ve giden kişi; belli olmayan alan boş gelir. */
public record SahaIsiResponse(
        SahaIsiTuru tur,
        Instant randevuZamani,
        Long gidenId,
        String gidenAdSoyad
) {
}
