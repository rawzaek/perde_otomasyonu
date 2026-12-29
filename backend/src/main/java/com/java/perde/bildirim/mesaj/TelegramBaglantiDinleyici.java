package com.java.perde.bildirim.mesaj;

import com.java.perde.bildirim.service.TelegramBaglantiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/**
 * Bota yazılanları okur. Müşteri bağlantıdaki "Başlat"a basınca Telegram bota "/start KOD" gönderir;
 * kod müşteriyi bulmaya, mesajın sohbet kimliği de ona yazmaya yarar.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramBaglantiDinleyici {

    private static final String BASLAT = "/start";

    private final TelegramBotu telegramBotu;
    private final TelegramBaglantiService baglantiService;

    private long sonrakiId = 0;
    private boolean ulasilamiyor = false; // Aynı uyarı her denemede günlüğe yazılmasın diye

    // Bir okuma bittikten 1 saniye sonra yenisi başlar. Bot ayarlı değilse hiçbir şey yapmaz.
    @Scheduled(fixedDelay = 1000)
    public void mesajlariOku() {
        if (!telegramBotu.hazir()) {
            return;
        }
        try {
            for (TelegramGuncellemesi guncelleme : telegramBotu.yeniMesajlar(sonrakiId)) {
                sonrakiId = guncelleme.id() + 1;
                isle(guncelleme.message());
            }
            ulasilamiyor = false;
        } catch (RestClientException hata) {
            if (!ulasilamiyor) {
                // Hatanın kendi mesajı yazılmaz: içindeki adreste bot token'ı bulunabilir
                log.warn("Telegram'dan mesajlar okunamadı: {}", hata.getClass().getSimpleName());
            }
            ulasilamiyor = true;
        }
    }

    private void isle(TelegramGuncellemesi.Mesaj mesaj) {
        // Yalnız birebir sohbet: grup bağlanırsa müşterinin mesajlarını gruptaki herkes görürdü
        if (mesaj == null || mesaj.text() == null || !"private".equals(mesaj.chat().type())
                || !mesaj.text().startsWith(BASLAT)) {
            return;
        }
        String kod = mesaj.text().substring(BASLAT.length()).strip();
        String cevap;
        try {
            Optional<String> dukkanAdi = kod.isEmpty() ? Optional.empty() : baglantiService.kodlaBagla(kod, mesaj.chat().id());
            cevap = dukkanAdi.map(ad -> "Telegram hesabınız " + ad + " dükkanına bağlandı.")
                    .orElse("Bu bağlantı geçersiz ya da süresi dolmuş. Dükkandan yeni bir bağlantı isteyin.");
        } catch (RuntimeException hata) {
            log.error("Telegram bağlantısı kaydedilemedi", hata);
            cevap = "Şu an bağlanamadı. Lütfen bağlantıya biraz sonra tekrar basın.";
        }
        try {
            telegramBotu.yaz(mesaj.chat().id(), cevap);
        } catch (RestClientException hata) {
            // Bağlantı kaydedildi, sadece cevap gidemedi; sıradaki mesajlar yine işlenir
            log.warn("Telegram cevabı gönderilemedi: {}", hata.getClass().getSimpleName());
        }
    }

}
