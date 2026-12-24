package com.java.perde.uretim.olay;

/** Bir terzi dikiş işini alınca yayınlanır. Bildirim modülü @TransactionalEventListener ile dinleyebilir. */
public record DikisTalebiKabulEdildi(
        Long talepId,
        Long siparisId,
        Long dukkanId,
        Long terziId
) {
}
