package com.java.perde.finans.dto.response;

import com.java.perde.finans.enums.MaasOdemeTuru;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Bir maaş ya da avans ödemesi. */
public record MaasOdemesiResponse(
        Long id,
        MaasOdemeTuru tur,
        BigDecimal tutar,
        LocalDate odemeTarihi,
        String aciklama
) {
}
