package com.java.perde.siparis.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Sipariş oluşturma isteği. Dükkan token'dan gelir; adres müşterinin kendi adreslerinden biri olmalıdır. */
public record SiparisOlusturRequest(
        @NotNull(message = "Müşteri seçilmelidir")
        Long musteriId,

        @NotNull(message = "Adres seçilmelidir")
        Long adresId,

        @NotEmpty(message = "Siparişte en az bir kalem olmalı")
        List<@Valid SiparisKalemiIstegi> kalemler
) {
}
