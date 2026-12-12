package com.java.perde.siparis.dto.response;

import java.math.BigDecimal;

/** Bir kalemin bir ölçüsü (santimetre). kesinOlcu: evde alınan ölçü mü (true), dükkanda söylenen tahmini mi (false). */
public record OlcuResponse(
        Long id,
        BigDecimal en,
        BigDecimal boy,
        BigDecimal pileOrani,
        String camAciklamasi,
        boolean kesinOlcu
) {
}
