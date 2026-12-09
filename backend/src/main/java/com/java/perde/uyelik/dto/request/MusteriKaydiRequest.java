package com.java.perde.uyelik.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Müşteri kaydı isteği. Dükkan istekte yok, giriş yapanın token'ından alınır.
 * Meslek isteğe bağlıdır; aynı adlı müşterileri ayırmak için kullanılır. En az bir adres gerekir.
 */
public record MusteriKaydiRequest(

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
        String meslek,

        @NotEmpty(message = "En az bir adres girilmeli")
        @Valid // Listedeki her adresin kuralları da kontrol edilir
        List<AdresRequest> adresler

) {
}
