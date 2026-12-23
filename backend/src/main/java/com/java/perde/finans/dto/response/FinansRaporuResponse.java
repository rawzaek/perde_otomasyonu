package com.java.perde.finans.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Aylık finans raporu: seçilen ayın özeti, dökümleri ve son 6 ayın karşılaştırması. */
public record FinansRaporuResponse(
        AyOzeti ozet,
        List<Dokum> tahsilatDokumu, // Ödeme yöntemine göre
        List<Dokum> giderDokumu,    // Gider kategorisine göre
        List<AyOzeti> sonAylar      // Eskiden yeniye; son eleman seçilen ay
) {

    /** net = tahsilat - gider - maas */
    public record AyOzeti(String ay, BigDecimal tahsilat, BigDecimal gider, BigDecimal maas, BigDecimal net) {
    }

    public record Dokum(String ad, BigDecimal toplam) {
    }

}
