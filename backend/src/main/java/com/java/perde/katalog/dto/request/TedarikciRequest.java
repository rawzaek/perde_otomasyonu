package com.java.perde.katalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Yeni tedarikçi firma: ad ve telefon. */
public record TedarikciRequest(

        @NotBlank(message = "Tedarikçi adı boş olamaz")
        @Size(max = 100, message = "Tedarikçi adı en fazla 100 karakter olabilir")
        String ad,

        @NotBlank(message = "Telefon boş olamaz")
        @Size(max = 20, message = "Telefon en fazla 20 karakter olabilir")
        String telefon

) {
}
