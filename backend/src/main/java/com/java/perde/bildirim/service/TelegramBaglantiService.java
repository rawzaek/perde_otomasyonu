package com.java.perde.bildirim.service;

import com.java.perde.bildirim.dto.response.TelegramBaglantisiResponse;
import com.java.perde.bildirim.dto.response.TelegramDurumuResponse;

import java.util.Optional;

/** Müşterinin Telegram'ını bağlama iş mantığı arayüzü. */
public interface TelegramBaglantiService {

    // Bot açık mı, müşteri bağlı mı. Müşteri başka dükkanınsa ya da yoksa 404.
    TelegramDurumuResponse durum(Long dukkanId, Long musteriId);

    // Müşteri için tek kullanımlık bağlantı üretir; önceki bağlantısı geçersiz olur. Bot açık değilse 400.
    TelegramBaglantisiResponse olustur(Long dukkanId, Long musteriId);

    // Müşterinin Telegram'ını ayırır ve bekleyen bağlantısını geçersiz yapar.
    void kaldir(Long dukkanId, Long musteriId);

    // Müşteri bağlantıya basınca çağrılır: kodun sahibine sohbet kimliğini yazar, kodu siler.
    // Bağlandığı dükkanın adını döner; kod yanlışsa ya da süresi dolmuşsa boş döner.
    Optional<String> kodlaBagla(String kod, long sohbetId);

}
