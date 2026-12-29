package com.java.perde.uyelik.dto.request;

import com.java.perde.uyelik.enums.Yetki;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/** Elemanın yeni yetkileri; eskilerin yerine geçer. Boş liste bütün yetkileri kaldırır, hiç gönderilmemesi hatadır. */
public record ElemanYetkileriRequest(
        @NotNull(message = "Yetkiler gönderilmeli")
        Set<@NotNull(message = "Yetki boş olamaz") Yetki> yetkiler
) {
}
