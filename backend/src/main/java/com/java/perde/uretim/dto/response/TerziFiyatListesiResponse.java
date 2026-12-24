package com.java.perde.uretim.dto.response;

import java.util.List;

/** Terzinin bir fiyat listesi. Ana listede dükkan bilgileri boştur (null). */
public record TerziFiyatListesiResponse(
        Long dukkanId,
        String dukkanAd,
        List<TerziFiyatKalemiResponse> kalemler
) {
}
