package com.java.perde.siparis.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/** İptali fabrikaya bildirilen kalemler. */
public record FabrikaIptaliRequest(
        @NotEmpty(message = "En az bir ürün seçilmeli")
        Set<@NotNull(message = "Ürün boş olamaz") Long> kalemIdler
) {
}
