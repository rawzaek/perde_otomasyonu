package com.java.perde.katalog.dto.request;

import com.java.perde.katalog.enums.UrunAilesi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Yeni ürün türü. Aile: KUMASLI, MEKANIZMALI, METRELIK ya da TADILAT. */
public record UrunTuruOlusturRequest(

        @NotBlank(message = "Ürün türü adı boş olamaz")
        @Size(max = 100, message = "Ürün türü adı en fazla 100 karakter olabilir")
        String ad,

        @NotNull(message = "Ürün ailesi seçilmelidir")
        UrunAilesi aile

) {
}
