package com.java.perde.siparis.dto.request;

import jakarta.validation.constraints.NotNull;

/** Patronun işe göndereceği kişi; kendisi de olabilir. */
public record GidenRequest(
        @NotNull(message = "Gidecek kişi seçilmeli")
        Long calisanId
) {
}
