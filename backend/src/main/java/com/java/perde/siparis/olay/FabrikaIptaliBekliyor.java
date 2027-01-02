package com.java.perde.siparis.olay;

/**
 * Fabrikaya ürünü verilmiş bir sipariş iptal edilince yayınlanır: dükkanın iptali fabrikaya haber vermesi gerekir.
 * Bildirim modülü @TransactionalEventListener ile dinler.
 */
public record FabrikaIptaliBekliyor(
        Long siparisId,
        Long dukkanId
) {
}
