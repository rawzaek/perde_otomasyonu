package com.java.perde.uretim.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

/** Dikiş talebinin gönderileceği terziler. */
public record DikisTalebiRequest(

        @NotEmpty(message = "En az bir terzi seçilmeli")
        Set<@NotNull(message = "Terzi boş olamaz") Long> terziIdler

) {
}
