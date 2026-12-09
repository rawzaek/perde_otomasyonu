package com.java.perde.katalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dükkanın kendi korniş tipi: kod ve açıklamalı ad. */
public record KornisTipiOlusturRequest(

        @NotBlank(message = "Kod boş olamaz")
        @Size(max = 50, message = "Kod en fazla 50 karakter olabilir")
        String kod,

        @NotBlank(message = "Ad boş olamaz")
        @Size(max = 100, message = "Ad en fazla 100 karakter olabilir")
        String ad

) {
}
