package com.java.perde.uyelik.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * "Dükkan oluştur" isteğinin gövdesi. Kurallar @Valid ile çalışır; ihlalde 400 ve alan bazlı hata döner.
 * Uzunluklar entity sütunlarıyla aynıdır. Şifre üst sınırı 72: BCrypt'in limiti.
 */
public record DukkanOlusturRequest(

        @NotBlank(message = "Dükkan adı boş olamaz") // null, boş ve sadece boşluktan oluşan değer olamaz
        @Size(max = 100, message = "Dükkan adı en fazla 100 karakter olabilir") // Uzunluk sınırı
        String dukkanAd,

        @NotBlank(message = "Ad boş olamaz")
        @Size(max = 100, message = "Ad en fazla 100 karakter olabilir")
        String ad,

        @NotBlank(message = "Soyad boş olamaz")
        @Size(max = 100, message = "Soyad en fazla 100 karakter olabilir")
        String soyad,

        @NotBlank(message = "Telefon boş olamaz")
        @Size(max = 20, message = "Telefon en fazla 20 karakter olabilir")
        String telefon,

        @NotBlank(message = "E-posta boş olamaz")
        @Email(message = "E-posta biçimi geçersiz") // ornek@alanadi.com biçimini kontrol eder
        @Size(max = 255, message = "E-posta en fazla 255 karakter olabilir")
        String eposta,

        @NotBlank(message = "Şifre boş olamaz")
        @Size(min = 8, max = 72, message = "Şifre 8 ile 72 karakter arasında olmalı")
        String sifre

) implements KayitBilgileri {
}
