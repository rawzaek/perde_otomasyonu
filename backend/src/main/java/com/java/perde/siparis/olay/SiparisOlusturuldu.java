package com.java.perde.siparis.olay;

/** Yeni sipariş açılınca yayınlanır (tadilat siparişi dahil). Bildirim modülü @TransactionalEventListener ile dinler. */
public record SiparisOlusturuldu(
        Long siparisId,
        Long dukkanId,
        boolean tadilat
) {
}
