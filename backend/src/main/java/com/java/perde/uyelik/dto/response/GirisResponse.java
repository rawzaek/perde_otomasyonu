package com.java.perde.uyelik.dto.response;

/** Giriş cevabı: token ve geçerlilik süresi (saniye). Mobil uygulama token'ı sonraki isteklerde gönderir. */
public record GirisResponse(
        String token,
        long sureSaniye
) {
}
