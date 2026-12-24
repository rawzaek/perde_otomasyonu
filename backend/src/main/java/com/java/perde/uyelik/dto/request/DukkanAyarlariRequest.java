package com.java.perde.uyelik.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Dükkan ayarları. Telefon, adres ve IBAN isteğe bağlıdır; boş gönderilirse silinir. */
public record DukkanAyarlariRequest(

        @NotBlank(message = "Dükkan adı boş olamaz")
        @Size(max = 100, message = "Dükkan adı en fazla 100 karakter olabilir")
        String ad,

        @Size(max = 20, message = "Telefon en fazla 20 karakter olabilir")
        String telefon,

        @Size(max = 500, message = "Adres en fazla 500 karakter olabilir")
        String adres,

        @NotNull(message = "Kapora oranı boş olamaz")
        @DecimalMin(value = "0", message = "Kapora oranı 0'dan küçük olamaz")
        @DecimalMax(value = "100", message = "Kapora oranı 100'den büyük olamaz")
        @Digits(integer = 3, fraction = 2, message = "Kapora oranında en fazla 2 ondalık basamak olabilir")
        BigDecimal kaporaOrani,

        @Size(max = 50, message = "IBAN en fazla 50 karakter olabilir")
        String iban,

        @Size(max = 150, message = "Hesap sahibi en fazla 150 karakter olabilir")
        String ibanSahibi

) {
}
