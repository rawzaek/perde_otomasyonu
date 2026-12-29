package com.java.perde.uyelik.dto.request;

import jakarta.validation.constraints.NotNull;

/** Elemanın giriş izni: false girişini kapatır, true yeniden açar. Boolean (büyük harfli): gönderilmediği anlaşılabilsin. */
public record ElemanGirisIzniRequest(
        @NotNull(message = "Giriş izni gönderilmeli")
        Boolean aktif
) {
}
