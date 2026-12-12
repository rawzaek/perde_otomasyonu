package com.java.perde.uyelik.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Müşterinin bir adresi. Başlık (Ev, İş gibi) ve mahalle isteğe bağlıdır. */
public record AdresRequest(

        @Size(max = 50, message = "Adres başlığı en fazla 50 karakter olabilir")
        String baslik,

        @NotBlank(message = "İl boş olamaz")
        @Size(max = 50, message = "İl en fazla 50 karakter olabilir")
        String il,

        @NotBlank(message = "İlçe boş olamaz")
        @Size(max = 50, message = "İlçe en fazla 50 karakter olabilir")
        String ilce,

        @Size(max = 100, message = "Mahalle en fazla 100 karakter olabilir")
        String mahalle,

        @NotBlank(message = "Açık adres boş olamaz")
        @Size(max = 500, message = "Açık adres en fazla 500 karakter olabilir")
        String acikAdres

) {
}
