package com.java.perde.bildirim.dto.response;

import java.time.Instant;

/** Listedeki bir bildirim. siparisId, bu kişinin açabileceği sipariştir; açamayacağı ya da sipariş yoksa boştur. */
public record BildirimResponse(Long id, String metin, Long siparisId, boolean okundu, Instant zaman) {
}
