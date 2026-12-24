package com.java.perde.siparis.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Sipariş iptal isteği. Gerekçe düz metindir ve zorunludur. */
public record SiparisIptalRequest(
        @NotBlank(message = "İptal gerekçesi boş olamaz")
        @Size(max = 500, message = "İptal gerekçesi en fazla 500 karakter olabilir")
        String gerekce
) {
}
