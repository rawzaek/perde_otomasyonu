package com.java.perde.uyelik.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** "Kod gir" ile katılma isteği: davet kodu ve kişinin bilgileri. Rol ve yetkiler koddan gelir, istekte yoktur. */
public record KatilRequest(

        @NotBlank(message = "Davet kodu boş olamaz")
        @Size(max = 20, message = "Davet kodu en fazla 20 karakter olabilir")
        String kod,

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
        @Email(message = "E-posta biçimi geçersiz")
        @Size(max = 255, message = "E-posta en fazla 255 karakter olabilir")
        String eposta,

        @NotBlank(message = "Şifre boş olamaz")
        @Size(min = 8, max = 72, message = "Şifre 8 ile 72 karakter arasında olmalı")
        String sifre

) implements KayitBilgileri {
}
