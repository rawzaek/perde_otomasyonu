package com.java.perde.siparis.olay;

/** Sipariş müşterinin onayını beklerken ölçüsü düzeltilip fiyatı değişince yayınlanır: müşteriye yeni fiyat sorulmalı. */
public record OnaydakiFiyatDegisti(
        Long siparisId,
        Long dukkanId
) {
}
