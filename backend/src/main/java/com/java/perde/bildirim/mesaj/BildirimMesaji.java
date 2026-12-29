package com.java.perde.bildirim.mesaj;

/**
 * Kaydedilen bir bildirimin dışarıya gönderilecek hâli. Entity yerine düz değer taşır, çünkü gönderim
 * veritabanı işlemi bittikten sonra başka bir iş parçacığında yapılır.
 * telegramSohbetId, kişi Telegram'ını henüz bağlamadıysa boştur.
 */
public record BildirimMesaji(String aliciAdi, Long telegramSohbetId, String metin) {

}
