package com.java.perde.finans.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Bir elemanın seçilen aydaki maaş durumu. Maaş tanımlı değilse maas ve kalan boştur (null). */
public record MaasDurumuResponse(
        Long elemanId,
        String adSoyad,
        BigDecimal maas,
        BigDecimal odenen, // Maaş + avans
        BigDecimal kalan,
        List<MaasOdemesiResponse> odemeler
) {
}
