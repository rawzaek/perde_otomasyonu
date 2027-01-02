package com.java.perde.bildirim.dto.response;

import java.time.Instant;

/** "Kim ne yaptı" listesinin bir satırı. yapanAdi boşsa işlemi sistem yapmıştır; sipariş alanları boş olabilir. */
public record HareketResponse(Long id, String yapanAdi, String aciklama, Long siparisId, String musteriAdi,
                              Instant zaman) {
}
