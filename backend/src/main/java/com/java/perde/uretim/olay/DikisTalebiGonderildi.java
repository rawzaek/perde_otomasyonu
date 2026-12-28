package com.java.perde.uretim.olay;

import java.util.List;

/**
 * Patron dikiş talebi gönderince yayınlanır; terziIdler: haber verilecek terziler.
 * Bildirim modülü @TransactionalEventListener ile dinleyebilir (kayıt kesinleşince çalışır).
 */
public record DikisTalebiGonderildi(
        Long talepId,
        Long siparisId,
        Long dukkanId,
        List<Long> terziIdler,
        boolean tadilat // Bildirimde "tadilat işi" diye yazılabilsin
) {
}
