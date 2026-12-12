package com.java.perde.uyelik.dto.request;

import com.java.perde.uyelik.enums.DavetTuru;
import com.java.perde.uyelik.enums.Yetki;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/** Davet kodu isteği: kod kimin için, eleman kodunda hangi yetkilerle. Yetkiler boş ya da hiç gönderilmeyebilir. */
public record DavetKoduOlusturRequest(
        @NotNull(message = "Davet türü boş olamaz")
        DavetTuru tur,

        Set<Yetki> yetkiler
) {
}
