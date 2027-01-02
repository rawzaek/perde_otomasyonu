package com.java.perde.uretim.olay;

import java.util.List;

/** Patron, kimse almadan talebi geri çekince yayınlanır; terziIdler: talebin gönderilmiş olduğu terziler. */
public record DikisTalebiGeriCekildi(
        Long talepId,
        Long siparisId,
        Long dukkanId,
        List<Long> terziIdler,
        boolean tadilat
) {
}
