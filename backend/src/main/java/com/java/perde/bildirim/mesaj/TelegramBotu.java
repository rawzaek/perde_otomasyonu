package com.java.perde.bildirim.mesaj;

import com.java.perde.ortak.exception.IsKuraliException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** Müşterilerin yazdığı bot. Token ayarlı değilse "hazır değil" der; uygulamanın geri kalanı etkilenmez. */
@Component
public class TelegramBotu {

    private final TelegramIstemcisi istemci; // Bot ayarlı değilse null
    private volatile String kullaniciAdi;    // Telegram'a bir kez sorulur, sonra buradan okunur

    @Autowired // İki constructor olduğu için Spring'in hangisini kullanacağı yazılır
    public TelegramBotu(@Value("${telegram.bot-token:}") String botToken) {
        this(botToken.isBlank() ? null : new TelegramIstemcisi(botToken.strip()));
    }

    // Testte sahte istemci vermek için
    TelegramBotu(TelegramIstemcisi istemci) {
        this.istemci = istemci;
    }

    public boolean hazir() {
        return istemci != null;
    }

    // Bağlantı adresinde kullanılan ad (t.me/...). Bot yoksa ya da Telegram'a ulaşılamıyorsa 400.
    public String kullaniciAdi() {
        if (!hazir()) {
            throw new IsKuraliException("Telegram botu henüz açılmadı");
        }
        if (kullaniciAdi == null) {
            try {
                kullaniciAdi = istemci.getMe();
            } catch (RestClientException hata) {
                // Hata olduğu gibi yayılmaz: içindeki adreste bot token'ı bulunabilir
                throw new IsKuraliException("Telegram'a şu an ulaşılamıyor, biraz sonra tekrar deneyin");
            }
        }
        return kullaniciAdi;
    }

    // Bota yazılan yeni mesajlar. sonrakiId: bundan önceki mesajlar işlendi, Telegram onları bir daha göndermez.
    List<TelegramGuncellemesi> yeniMesajlar(long sonrakiId) {
        return istemci.getUpdates(sonrakiId);
    }

    void yaz(long sohbetId, String metin) {
        istemci.sendMessage(sohbetId, metin);
    }

    void butonaBasildiginiBildir(String basimId) {
        istemci.answerCallbackQuery(basimId);
    }

    void butonlariKaldir(long sohbetId, long mesajId) {
        istemci.editMessageReplyMarkup(sohbetId, mesajId);
    }

}
