package com.java.perde.bildirim.mesaj;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Adapter: uygulamanın gonder(BildirimMesaji) çağrısını Telegram'ın sendMessage(chatId, text) çağrısına çevirir.
 * Telegram'daki bir hata uygulamayı etkilemez, sadece günlüğe (log) yazılır; bildirim zaten veritabanındadır.
 */
@Slf4j
@RequiredArgsConstructor
public class TelegramMesajAdapter implements MesajGonderici {

    private final TelegramIstemcisi telegramIstemcisi;

    @Override
    public void gonder(BildirimMesaji mesaj) {
        if (mesaj.telegramSohbetId() == null) {
            return; // Kişi Telegram'ını bağlamamış; bildirimi uygulamada görür
        }
        try {
            telegramIstemcisi.sendMessage(mesaj.telegramSohbetId(), mesaj.metin(), mesaj.butonlar());
        } catch (RestClientResponseException hata) {
            // Hatanın kendi mesajı yazılmaz: içindeki adreste bot token'ı bulunabilir
            log.warn("Telegram mesajı gönderilemedi, cevap kodu: {}", hata.getStatusCode().value());
        } catch (RestClientException hata) {
            log.warn("Telegram'a ulaşılamadı: {}", hata.getClass().getSimpleName());
        }
    }

}
