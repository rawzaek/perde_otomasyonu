package com.java.perde.bildirim.mesaj;

import com.java.perde.bildirim.service.TelegramBaglantiService;
import com.java.perde.ortak.exception.IsKuraliException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Müşteri "Başlat"a basınca ne olur? Gerçek Telegram'a gidilmez, sunucu sahtedir. */
@ExtendWith(OutputCaptureExtension.class) // Konsola yazılanı okumak için
class TelegramBaglantiDinleyiciTest {

    private static final String TOKEN = "123:deneme-token";
    private static final String ADRES = "https://api.telegram.org/bot" + TOKEN + "/";

    private final TelegramBaglantiService baglantiService = mock(TelegramBaglantiService.class);
    private MockRestServiceServer telegram;
    private TelegramBotu bot;
    private TelegramBaglantiDinleyici dinleyici;

    @BeforeEach
    void hazirla() {
        RestClient.Builder baglanti = RestClient.builder();
        telegram = MockRestServiceServer.bindTo(baglanti).build();
        bot = new TelegramBotu(new TelegramIstemcisi(baglanti, TOKEN));
        dinleyici = new TelegramBaglantiDinleyici(bot, baglantiService);
    }

    @Test
    void baslataBasanMusteriBaglanirVeMesajTekrarOkunmaz() {
        when(baglantiService.kodlaBagla("KOD-1", 777L)).thenReturn(Optional.of("Örnek Perde"));
        mesajGelsin(0, mesaj(41, "/start KOD-1", "private"));
        cevapBeklensin("Telegram hesabınız Örnek Perde dükkanına bağlandı.");
        mesajGelsin(42, ""); // 41 işlendi, sonraki okuma 42'den başlar

        dinleyici.mesajlariOku();
        dinleyici.mesajlariOku();

        telegram.verify();
    }

    @Test
    void gecersizKoddaKisiyeYeniBaglantiIstemesiSoylenir() {
        when(baglantiService.kodlaBagla("ESKI", 777L)).thenReturn(Optional.empty());
        mesajGelsin(0, mesaj(1, "/start ESKI", "private"));
        cevapBeklensin("Bu bağlantı geçersiz ya da süresi dolmuş. Dükkandan yeni bir bağlantı isteyin.");

        dinleyici.mesajlariOku();

        telegram.verify();
    }

    @Test
    void grupVeBaskaYazilarBaglamaz() {
        mesajGelsin(0, mesaj(1, "/start KOD-1", "group") + "," + mesaj(2, "merhaba", "private") + ",{\"update_id\": 3}");

        dinleyici.mesajlariOku();

        verify(baglantiService, never()).kodlaBagla(anyString(), anyLong());
        telegram.verify(); // Cevap da gitmez
    }

    @Test
    void telegramaUlasilamazsaTekUyariYazilirVeTokenGorunmez(CapturedOutput konsol) {
        telegram.expect(requestTo(okuma(0))).andRespond(withStatus(HttpStatus.BAD_GATEWAY));
        telegram.expect(requestTo(okuma(0))).andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        dinleyici.mesajlariOku();
        dinleyici.mesajlariOku();

        assertEquals(2, konsol.getAll().split("mesajlar okunamadı", -1).length); // Bir kez geçiyor
        assertFalse(konsol.getAll().contains(TOKEN));
    }

    @Test
    void botYoksaHicbirSeyYapilmaz() {
        TelegramBotu botYok = new TelegramBotu("");

        new TelegramBaglantiDinleyici(botYok, baglantiService).mesajlariOku();

        assertFalse(botYok.hazir());
        assertThrows(IsKuraliException.class, botYok::kullaniciAdi);
        verifyNoInteractions(baglantiService);
    }

    @Test
    void botunAdiTelegramaBirKezSorulur() {
        telegram.expect(requestTo(ADRES + "getMe")).andRespond(withSuccess(
                "{\"ok\": true, \"result\": {\"id\": 9, \"is_bot\": true, \"username\": \"ornek_perde_bot\"}}",
                MediaType.APPLICATION_JSON));

        assertEquals("ornek_perde_bot", bot.kullaniciAdi());
        assertEquals("ornek_perde_bot", bot.kullaniciAdi()); // İkinci istek gitseydi sahte sunucu hata verirdi
        assertTrue(bot.hazir());
    }

    private void mesajGelsin(long sonrakiId, String kayitlar) {
        telegram.expect(requestTo(okuma(sonrakiId)))
                .andRespond(withSuccess("{\"ok\": true, \"result\": [" + kayitlar + "]}", MediaType.APPLICATION_JSON));
    }

    private void cevapBeklensin(String metin) {
        telegram.expect(requestTo(ADRES + "sendMessage"))
                .andExpect(content().json("{\"chat_id\": 777, \"text\": \"" + metin + "\"}"))
                .andRespond(withSuccess("{\"ok\": true}", MediaType.APPLICATION_JSON));
    }

    private static String okuma(long sonrakiId) {
        return ADRES + "getUpdates?timeout=5&offset=" + sonrakiId;
    }

    private static String mesaj(long id, String yazi, String sohbetTuru) {
        return "{\"update_id\": " + id + ", \"message\": {\"message_id\": 5, \"text\": \"" + yazi
                + "\", \"chat\": {\"id\": 777, \"type\": \"" + sohbetTuru + "\"}}}";
    }

}
