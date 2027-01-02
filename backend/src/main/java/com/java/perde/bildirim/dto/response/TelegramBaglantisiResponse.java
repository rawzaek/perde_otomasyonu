package com.java.perde.bildirim.dto.response;

import java.time.Instant;

/** Müşteriye gönderilecek tek kullanımlık Telegram bağlantısı. */
public record TelegramBaglantisiResponse(String adres, Instant gecerlilikBitisi) {
}
