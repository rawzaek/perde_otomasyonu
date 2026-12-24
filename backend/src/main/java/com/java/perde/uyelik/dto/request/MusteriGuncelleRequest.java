package com.java.perde.uyelik.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Müşteri bilgilerini güncelleme isteği. Adresler burada değişmez; yeni adres ayrı uç noktadan eklenir. */
public record MusteriGuncelleRequest(

        @NotBlank(message = "Ad boş olamaz")
        @Size(max = 100, message = "Ad en fazla 100 karakter olabilir")
        String ad,

        @NotBlank(message = "Soyad boş olamaz")
        @Size(max = 100, message = "Soyad en fazla 100 karakter olabilir")
        String soyad,

        @NotBlank(message = "Telefon boş olamaz")
        @Size(max = 20, message = "Telefon en fazla 20 karakter olabilir")
        String telefon,

        @Size(max = 100, message = "Meslek en fazla 100 karakter olabilir")
        String meslek

) {
}
