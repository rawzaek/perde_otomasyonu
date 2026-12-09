package com.java.perde.uyelik.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Terzinin, patronun verdiği terzi kodunu girerek bir dükkana bağlanma isteği. */
public record DukkanaBaglanRequest(

        @NotBlank(message = "Davet kodu boş olamaz")
        @Size(max = 20, message = "Davet kodu en fazla 20 karakter olabilir")
        String kod

) {
}
