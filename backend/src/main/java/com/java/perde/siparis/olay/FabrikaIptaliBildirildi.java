package com.java.perde.siparis.olay;

/** Dükkan iptali fabrikaya (tedarikçiye) bildirdiğini işaretleyince yayınlanır; her sipariş ve tedarikçi için bir kez. */
public record FabrikaIptaliBildirildi(
        Long siparisId,
        Long dukkanId,
        String tedarikciAd
) {
}
