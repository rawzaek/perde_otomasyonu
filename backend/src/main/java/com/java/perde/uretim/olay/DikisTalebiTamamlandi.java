package com.java.perde.uretim.olay;

/** İşi alan terzi dikişi bitirince yayınlanır. Bildirim modülü @TransactionalEventListener ile dinler. */
public record DikisTalebiTamamlandi(
        Long talepId,
        Long siparisId,
        Long dukkanId,
        Long terziId
) {
}
