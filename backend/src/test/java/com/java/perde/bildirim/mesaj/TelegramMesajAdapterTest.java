package com.java.perde.bildirim.mesaj;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Telegram'a giden istek, hatalar ve konsol yedeği. Gerçek Telegram'a gidilmez, sunucu sahtedir. */
@ExtendWith(OutputCaptureExtension.class) // Konsola yazılanı okumak için
class TelegramMesajAdapterTest {

    private static final String TOKEN = "123:deneme-token";
    private static final String ADRES = "https://api.telegram.org/bot123:deneme-token/sendMessage";
    private static final BildirimMesaji MESAJ = new BildirimMesaji("Pelin Test", 777L, "Yeni sipariş: 42");

    private MockRestServiceServer telegram;
    private MesajGonderici gonderici;

    @BeforeEach
    void hazirla() {
        RestClient.Builder baglanti = RestClient.builder();
        telegram = MockRestServiceServer.bindTo(baglanti).build();
        gonderici = new TelegramMesajAdapter(new TelegramIstemcisi(baglanti, TOKEN));
    }

    @Test
    void bildirimTelegraminIstedigiBicimeCevrilir() {
        telegram.expect(requestTo(ADRES)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"chat_id\": 777, \"text\": \"Yeni sipariş: 42\"}"))
                .andRespond(withSuccess("{\"ok\": true}", MediaType.APPLICATION_JSON));

        gonderici.gonder(MESAJ);

        telegram.verify();
    }

    @Test
    void butonlarMesajinAltindaGider() {
        telegram.expect(requestTo(ADRES)).andExpect(content().json("""
                {"chat_id": 777, "text": "Fiyat 8.500 TL", "reply_markup": {"inline_keyboard": [[
                    {"text": "Onaylıyorum", "callback_data": "fiyat:evet:5:42:8500.00"},
                    {"text": "Onaylamıyorum", "callback_data": "fiyat:hayir:5:42:8500.00"}]]}}"""))
                .andRespond(withSuccess("{\"ok\": true}", MediaType.APPLICATION_JSON));

        gonderici.gonder(new BildirimMesaji("Ayşe Test", 777L, "Fiyat 8.500 TL",
                FiyatCevabi.butonlar(5L, 42L, new BigDecimal("8500.00"))));

        telegram.verify();
    }

    @Test
    void telegraminiBaglamayanaIstekGitmez() {
        gonderici.gonder(new BildirimMesaji("Okan Test", null, "Yeni sipariş: 42"));

        telegram.verify(); // Beklenmeyen bir istek gitseydi sahte sunucu hata verirdi
    }

    @Test
    void telegramReddederseHataYayilmazVeTokenGorunmez(CapturedOutput konsol) {
        telegram.expect(requestTo(ADRES)).andRespond(withStatus(HttpStatus.FORBIDDEN)); // Kişi botu engellemiş

        gonderici.gonder(MESAJ);

        assertTrue(konsol.getAll().contains("cevap kodu: 403"));
        assertFalse(konsol.getAll().contains(TOKEN));
    }

    @Test
    void internetYoksaHataYayilmazVeTokenGorunmez(CapturedOutput konsol) {
        telegram.expect(requestTo(ADRES)).andRespond(withException(new IOException("bağlantı yok")));

        gonderici.gonder(MESAJ);

        assertTrue(konsol.getAll().contains("Telegram'a ulaşılamadı"));
        assertFalse(konsol.getAll().contains(TOKEN));
    }

    @Test
    void tokenYoksaKonsolaYazilir(CapturedOutput konsol) {
        MesajGonderici yedek = new MesajConfig().mesajGonderici("");

        yedek.gonder(MESAJ);

        assertInstanceOf(KonsolMesajGonderici.class, yedek);
        assertTrue(konsol.getAll().contains("Pelin Test kişisine: Yeni sipariş: 42"));
    }

    @Test
    void tokenVarsaTelegramSecilir() {
        assertInstanceOf(TelegramMesajAdapter.class, new MesajConfig().mesajGonderici(TOKEN));
    }

}
