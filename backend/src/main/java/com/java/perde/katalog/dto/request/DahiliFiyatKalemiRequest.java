package com.java.perde.katalog.dto.request;

import com.java.perde.katalog.enums.HesapBirimi;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Dahili fiyat kalemi ekleme ve güncelleme isteği: işlem adı, birim fiyat ve neyle çarpılacağı. */
public record DahiliFiyatKalemiRequest(

        @NotBlank(message = "İşlem adı boş olamaz")
        @Size(max = 100, message = "İşlem adı en fazla 100 karakter olabilir")
        String ad,

        @NotNull(message = "Birim fiyat boş olamaz")
        @PositiveOrZero(message = "Birim fiyat negatif olamaz")
        @Digits(integer = 10, fraction = 2, message = "Birim fiyat en fazla 10 basamak ve 2 kuruş basamağı içerebilir")
        BigDecimal birimFiyat,

        @NotNull(message = "Hesap birimi seçilmelidir")
        HesapBirimi hesapBirimi

) {
}
