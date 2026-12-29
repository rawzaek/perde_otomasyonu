package com.java.perde.bildirim.dto.response;

import java.util.List;

/** Sistem hareketlerinin bir sayfası. devamiVar: daha eski hareketler var. */
public record HareketSayfasiResponse(List<HareketResponse> hareketler, boolean devamiVar) {
}
