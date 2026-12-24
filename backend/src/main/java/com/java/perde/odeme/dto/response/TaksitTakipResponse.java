package com.java.perde.odeme.dto.response;

import java.math.BigDecimal;

/** Taksit takip listesindeki bir satır. kalanBorc: siparişin bütün kalan borcu. */
public record TaksitTakipResponse(
        TaksitResponse taksit,
        int taksitSayisi,
        Long siparisId,
        String musteriAdSoyad,
        String musteriTelefon,
        BigDecimal kalanBorc
) {
}
