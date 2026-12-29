package com.java.perde.bildirim.mesaj;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

/**
 * Adapter deseninde "uyarlanan" (adaptee): Telegram'ın kendi dilini konuşur (sohbet kimliği, sendMessage, HTTP).
 * Bizim bildirimlerimizi tanımaz.
 */
public class TelegramIstemcisi {

    private final RestClient restClient;
    private final String botAdresi;

    public TelegramIstemcisi(String botToken) {
        this(RestClient.builder().requestFactory(zamanAsimliBaglanti()), botToken);
    }

    // Testte gerçek Telegram'a gitmemek için bağlantı dışarıdan verilebilir
    TelegramIstemcisi(RestClient.Builder baglanti, String botToken) {
        this.restClient = baglanti.build();
        this.botAdresi = "https://api.telegram.org/bot" + botToken + "/";
    }

    // Telegram 200 dışında cevap verirse ya da ulaşılamazsa RestClientException fırlatır
    public void sendMessage(long chatId, String text) {
        restClient.post()
                .uri(adres("sendMessage"))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("chat_id", chatId, "text", text))
                .retrieve()
                .toBodilessEntity();
    }

    // Botun Telegram'daki kullanıcı adı (ör. "ornek_perde_bot")
    public String getMe() {
        BotCevabi cevap = restClient.get().uri(adres("getMe")).retrieve().body(BotCevabi.class);
        return cevap.result().username();
    }

    // Bota yazılanlar. Yeni mesaj yoksa Telegram cevabı 5 saniye bekletir, böylece sürekli istek atılmaz.
    // offset: bundan küçük id'li mesajlar okunmuş sayılır ve bir daha gelmez.
    List<TelegramGuncellemesi> getUpdates(long offset) {
        MesajlarCevabi cevap = restClient.get()
                .uri(adres("getUpdates?timeout=5&offset=" + offset))
                .retrieve()
                .body(MesajlarCevabi.class);
        return cevap.result();
    }

    // Hazır URI verilir; metin verilseydi Spring token'daki ":" işaretini %3A'ya çevirirdi
    private URI adres(String metot) {
        return URI.create(botAdresi + metot);
    }

    // Telegram cevaplarının kullandığımız kısmı
    private record BotCevabi(Bot result) {
    }

    private record Bot(String username) {
    }

    private record MesajlarCevabi(List<TelegramGuncellemesi> result) {
    }

    // Telegram cevap vermezse sonsuza kadar beklenmez
    private static SimpleClientHttpRequestFactory zamanAsimliBaglanti() {
        SimpleClientHttpRequestFactory baglanti = new SimpleClientHttpRequestFactory();
        baglanti.setConnectTimeout(Duration.ofSeconds(5));
        baglanti.setReadTimeout(Duration.ofSeconds(10));
        return baglanti;
    }

}
