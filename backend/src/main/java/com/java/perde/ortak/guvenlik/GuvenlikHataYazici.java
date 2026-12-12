package com.java.perde.ortak.guvenlik;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;

/**
 * Güvenlik filtresinde oluşan hataları HataCevabi ile aynı JSON biçiminde yazar.
 * Filtreler controller'dan önce çalıştığı için @RestControllerAdvice bu hataları yakalayamaz.
 */
final class GuvenlikHataYazici {

    private GuvenlikHataYazici() {
    }

    static void yaz(HttpServletResponse cevap, int durum, String mesaj) throws IOException {
        cevap.setStatus(durum);
        cevap.setContentType("application/json");
        cevap.setCharacterEncoding("UTF-8");
        // Mesajlar sabit metin olduğu için JSON'a elle yazmak güvenlidir (tırnak veya özel karakter yok).
        cevap.getWriter().write("{\"zaman\":\"" + Instant.now() + "\",\"durum\":" + durum
                + ",\"mesaj\":\"" + mesaj + "\",\"alanHatalari\":null}");
    }

}
