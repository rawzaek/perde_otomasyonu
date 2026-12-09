package com.java.perde.katalog.dto.request;

import com.java.perde.katalog.enums.KarBirimi;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Kâr kuralı: birim (METRE ya da METREKARE) ve birim başına kâr tutarı. Ürün türü adresten gelir. */
public record KarKuraliRequest(

        @NotNull(message = "Birim seçilmelidir")
        KarBirimi birim,

        @NotNull(message = "Kâr tutarı boş olamaz")
        @PositiveOrZero(message = "Kâr tutarı negatif olamaz")
        @Digits(integer = 10, fraction = 2, message = "Kâr tutarı en fazla 10 basamak ve 2 kuruş basamağı içerebilir")
        BigDecimal tutar

) {
}
