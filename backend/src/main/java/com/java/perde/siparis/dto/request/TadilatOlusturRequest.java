package com.java.perde.siparis.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Tadilat siparişi isteği. Dükkan token'dan gelir; adres müşterinin kendi adreslerinden biri olmalıdır. */
public record TadilatOlusturRequest(
        @NotNull(message = "Müşteri seçilmelidir")
        Long musteriId,

        @NotNull(message = "Adres seçilmelidir")
        Long adresId,

        @NotEmpty(message = "En az bir perde girilmeli")
        List<@NotNull(message = "Perde boş olamaz") @Valid TadilatKalemiIstegi> perdeler
) {
}
