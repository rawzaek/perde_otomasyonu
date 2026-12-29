package com.java.perde.siparis.olay;

import com.java.perde.siparis.enums.SahaIsiTuru;

import java.time.Instant;

/**
 * Ölçü ya da montaj randevusu verilince veya zamanı değişince yayınlanır; aynı zaman yeniden kaydedilirse ya da
 * randevu kaldırılırsa yayınlanmaz. Bildirim modülü @TransactionalEventListener ile dinler.
 */
public record RandevuVerildi(
        Long siparisId,
        Long dukkanId,
        SahaIsiTuru tur,
        Instant zaman,
        boolean degisti // Önceden başka bir randevu vardı
) {
}
