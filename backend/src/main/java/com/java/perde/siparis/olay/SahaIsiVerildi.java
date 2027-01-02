package com.java.perde.siparis.olay;

import com.java.perde.siparis.enums.SahaIsiTuru;

import java.time.Instant;

/** Patron ölçüye ya da montaja gidecek kişiyi seçince yayınlanır. İşi kendisi üstlenen eleman için yayınlanmaz. */
public record SahaIsiVerildi(
        Long siparisId,
        Long dukkanId,
        SahaIsiTuru tur,
        Long gidenId,
        Instant randevuZamani // Randevu henüz verilmediyse null
) {
}
