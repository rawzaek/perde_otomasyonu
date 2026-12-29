package com.java.perde.bildirim.dto.response;

import java.util.List;

/** Bildirimlerin bir sayfası. devamiVar: daha eski bildirimler var, "Daha eskileri göster" düğmesi çıkar. */
public record BildirimSayfasiResponse(List<BildirimResponse> bildirimler, boolean devamiVar) {
}
