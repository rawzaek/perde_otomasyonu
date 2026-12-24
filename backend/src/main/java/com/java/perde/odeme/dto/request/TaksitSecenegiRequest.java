package com.java.perde.odeme.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Taksit seçeneği ekleme ve güncelleme isteği. */
public record TaksitSecenegiRequest(

        @NotBlank(message = "Ad boş olamaz")
        @Size(max = 100, message = "Ad en fazla 100 karakter olabilir")
        String ad,

        @NotNull(message = "Taksit sayısı boş olamaz")
        @Min(value = 2, message = "Taksit sayısı en az 2 olmalı")
        @Max(value = 36, message = "Taksit sayısı en fazla 36 olabilir")
        Integer taksitSayisi,

        @NotNull(message = "Vade farkı oranı boş olamaz")
        @DecimalMin(value = "0", message = "Vade farkı oranı 0'dan küçük olamaz")
        @DecimalMax(value = "100", message = "Vade farkı oranı 100'den büyük olamaz")
        @Digits(integer = 3, fraction = 2, message = "Vade farkı oranında en fazla 2 ondalık basamak olabilir")
        BigDecimal vadeFarkiOrani,

        @NotNull(message = "Aktif bilgisi boş olamaz")
        Boolean aktif

) {
}
