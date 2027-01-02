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
        gonder("sendMessage", Map.of("chat_id", chatId, "text", text));
    }

    // Butonlar mesajın altında yan yana durur; buton yoksa düz mesaj gider
    public void sendMessage(long chatId, String text, List<BildirimMesaji.Buton> butonlar) {
        if (butonlar.isEmpty()) {
            sendMessage(chatId, text);
            return;
        }
        List<Map<String, String>> satir = butonlar.stream()
                .map(b -> Map.of("text", b.yazi(), "callback_data", b.veri()))
                .toList();
        gonder("sendMessage", Map.of("chat_id", chatId, "text", text,
                "reply_markup", Map.of("inline_keyboard", List.of(satir))));
    }

    // Butona basıldığını aldığımızı söyler; yoksa Telegram butonda uzun süre "yükleniyor" gösterir
    void answerCallbackQuery(String callbackQueryId) {
        gonder("answerCallbackQuery", Map.of("callback_query_id", callbackQueryId));
    }

    // Yeni buton verilmediği için mesajdaki butonlar kalkar, yazısı durur
    void editMessageReplyMarkup(long chatId, long messageId) {
        gonder("editMessageReplyMarkup", Map.of("chat_id", chatId, "message_id", messageId));
    }

    private void gonder(String metot, Map<String, Object> govde) {
        restClient.post()
                .uri(adres(metot))
                .contentType(MediaType.APPLICATION_JSON)
                .body(govde)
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
