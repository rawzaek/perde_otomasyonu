package com.java.perde.siparis.olay;

/** Müşteri fiyatı onaylamayınca yayınlanır. Siparişin durumu değişmez; dükkanın müşteriyle görüşmesi gerekir. */
public record MusteriFiyatiReddetti(
        Long siparisId,
        Long dukkanId
) {
}
