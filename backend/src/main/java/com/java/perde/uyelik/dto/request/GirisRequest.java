package com.java.perde.uyelik.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Giriş isteğinin gövdesi. E-posta biçimi kontrol edilmez; yanlış bilgi zaten "Hatalı giriş" döner. */
public record GirisRequest(

        @NotBlank(message = "E-posta boş olamaz")
        String eposta,

        @NotBlank(message = "Şifre boş olamaz")
        String sifre

) {
}
