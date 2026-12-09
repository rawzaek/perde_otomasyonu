package com.java.perde.katalog.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Stor/jaluzi modeli ekleme ve güncelleme isteği. Fiyat alış fiyatıdır. Ürün türünün ailesi MEKANIZMALI olmalıdır. */
public record StorJaluziModeliRequest(

        @NotBlank(message = "Kod boş olamaz")
        @Size(max = 50, message = "Kod en fazla 50 karakter olabilir")
        String kod,

        @NotBlank(message = "Ad boş olamaz")
        @Size(max = 100, message = "Ad en fazla 100 karakter olabilir")
        String ad,

        @NotNull(message = "Fiyat boş olamaz")
        @PositiveOrZero(message = "Fiyat negatif olamaz")
        @Digits(integer = 10, fraction = 2, message = "Fiyat en fazla 10 basamak ve 2 kuruş basamağı içerebilir")
        BigDecimal fiyat,

        @NotNull(message = "Tedarikçi seçilmelidir")
        Long tedarikciId,

        @NotNull(message = "Ürün türü seçilmelidir")
        Long urunTuruId

) {
}
