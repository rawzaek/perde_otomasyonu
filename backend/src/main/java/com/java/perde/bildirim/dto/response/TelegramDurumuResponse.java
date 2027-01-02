package com.java.perde.bildirim.dto.response;

/** Müşterinin Telegram durumu. botHazir false ise bot henüz açılmamıştır, bağlantı oluşturulamaz. */
public record TelegramDurumuResponse(boolean botHazir, boolean bagli) {
}
