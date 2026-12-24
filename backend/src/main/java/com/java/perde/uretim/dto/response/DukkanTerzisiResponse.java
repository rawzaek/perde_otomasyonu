package com.java.perde.uretim.dto.response;

import java.util.List;

/** Patronun gördüğü terzi ve o terzinin bu dükkana özel fiyatları. */
public record DukkanTerzisiResponse(
        Long terziId,
        String adSoyad,
        String telefon,
        List<TerziFiyatKalemiResponse> kalemler
) {
}
