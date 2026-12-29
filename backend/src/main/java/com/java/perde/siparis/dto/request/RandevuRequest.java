package com.java.perde.siparis.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/** Müşteriye ne zaman gidileceği (ör. "2026-12-30T11:00:00Z"). */
public record RandevuRequest(
        @NotNull(message = "Randevu zamanı boş olamaz")
        @Future(message = "Randevu ileri bir zaman olmalı")
        Instant zaman
) {
}
