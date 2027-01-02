package com.java.perde.bildirim.mesaj;

import com.java.perde.bildirim.service.TelegramBaglantiService;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.service.FiyatOnayiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/**
 * Bota yazılanları okur. Müşteri bağlantıdaki "Başlat"a basınca Telegram bota "/start KOD" gönderir;
 * kod müşteriyi bulmaya, mesajın sohbet kimliği de ona yazmaya yarar. Fiyat mesajındaki butonlara basılınca da
 * haber buraya gelir.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramBaglantiDinleyici {

    private static final String BASLAT = "/start";

    private final TelegramBotu telegramBotu;
    private final TelegramBaglantiService baglantiService;
    private final FiyatOnayiService fiyatOnayiService;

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
                isle(guncelleme.butonBasimi());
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
        String sonuc;
        try {
            Optional<String> dukkanAdi = kod.isEmpty() ? Optional.empty() : baglantiService.kodlaBagla(kod, mesaj.chat().id());
            sonuc = dukkanAdi.map(ad -> "Telegram hesabınız " + ad + " dükkanına bağlandı.")
                    .orElse("Bu bağlantı geçersiz ya da süresi dolmuş. Dükkandan yeni bir bağlantı isteyin.");
        } catch (RuntimeException hata) {
            log.error("Telegram bağlantısı kaydedilemedi", hata);
            sonuc = "Şu an bağlanamadı. Lütfen bağlantıya biraz sonra tekrar basın.";
        }
        String cevap = sonuc;
        dene(() -> telegramBotu.yaz(mesaj.chat().id(), cevap));
    }

    // Müşteri fiyat mesajındaki "Onaylıyorum" ya da "Onaylamıyorum" butonuna bastı
    private void isle(TelegramGuncellemesi.ButonBasimi basim) {
        if (basim == null || basim.message() == null || !"private".equals(basim.message().chat().type())) {
            return;
        }
        Optional<FiyatCevabi> okunan = FiyatCevabi.oku(basim.data());
        if (okunan.isEmpty()) {
            return;
        }
        long sohbetId = basim.message().chat().id();
        FiyatCevabi cevap = okunan.get();
        dene(() -> telegramBotu.butonaBasildiginiBildir(basim.id()));
        String yazi;
        try {
            yazi = cevap.siparisId() + switch (fiyatOnayiService.cevapla(
                    cevap.dukkanId(), cevap.siparisId(), sohbetId, cevap.fiyat(), cevap.onay())) {
                case ONAYLANDI -> " numaralı siparişinizin fiyatını onayladınız. Siparişiniz hazırlanıyor, teşekkür ederiz.";
                case REDDEDILDI -> " numaralı siparişinizin fiyatını onaylamadığınızı dükkana ilettik. Sizinle görüşecekler.";
                case FIYAT_DEGISTI -> " numaralı siparişinizin fiyatı bu mesajdan sonra değişti. Lütfen yeni fiyatın yazdığı mesajdaki butonları kullanın.";
                case ONAY_BEKLEMIYOR -> " numaralı sipariş şu an fiyat onayı beklemiyor, bir şey yapmanıza gerek yok.";
            };
        } catch (KayitBulunamadiException hata) {
            yazi = "Bu sipariş bulunamadı. Lütfen dükkanı arayın.";
        } catch (RuntimeException hata) {
            log.error("Müşterinin fiyat cevabı kaydedilemedi", hata);
            dene(() -> telegramBotu.yaz(sohbetId, "Cevabınız şu an kaydedilemedi. Lütfen butona biraz sonra tekrar basın."));
            return; // Butonlar kalır ki tekrar basabilsin
        }
        String sonuc = yazi;
        dene(() -> telegramBotu.butonlariKaldir(sohbetId, basim.message().id()));
        dene(() -> telegramBotu.yaz(sohbetId, sonuc));
    }

    // Asıl iş kaydedildi, sadece Telegram'a cevap gidemedi: günlüğe yazılır, sıradaki mesajlar yine işlenir
    private static void dene(Runnable istek) {
        try {
            istek.run();
        } catch (RestClientException hata) {
            log.warn("Telegram cevabı gönderilemedi: {}", hata.getClass().getSimpleName());
        }
    }

}
