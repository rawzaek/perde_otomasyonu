package com.java.perde.bildirim.mesaj;

import java.util.List;

/**
 * Kaydedilen bir bildirimin dışarıya gönderilecek hâli. Entity yerine düz değer taşır, çünkü gönderim
 * veritabanı işlemi bittikten sonra başka bir iş parçacığında yapılır.
 * telegramSohbetId, kişi Telegram'ını henüz bağlamadıysa boştur. butonlar, mesajın altında çıkar; çoğu mesajda yoktur.
 */
public record BildirimMesaji(String aliciAdi, Long telegramSohbetId, String metin, List<Buton> butonlar) {

    public BildirimMesaji(String aliciAdi, Long telegramSohbetId, String metin) {
        this(aliciAdi, telegramSohbetId, metin, List.of());
    }

    // veri: butona basılınca Telegram'ın bota geri gönderdiği yazı
    public record Buton(String yazi, String veri) {
    }

}
