package com.java.perde.odeme.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Siparişin kalan tutarını taksitlendirme isteği. Sonraki taksitler ilk vadeden birer ay arayla gelir. */
public record TaksitPlaniRequest(

        @NotNull(message = "Taksit seçeneği boş olamaz")
        Long taksitSecenegiId,

        @NotNull(message = "İlk vade tarihi boş olamaz")
        LocalDate ilkVadeTarihi

) {
}
