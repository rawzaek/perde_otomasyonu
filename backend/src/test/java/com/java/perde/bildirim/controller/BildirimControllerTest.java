package com.java.perde.bildirim.controller;

import com.java.perde.bildirim.dto.response.TelegramDurumuResponse;
import com.java.perde.bildirim.service.BildirimService;
import com.java.perde.bildirim.service.SistemHareketiService;
import com.java.perde.bildirim.service.TelegramBaglantiService;
import com.java.perde.ortak.config.JwtConfig;
import com.java.perde.ortak.config.SecurityConfig;
import com.java.perde.ortak.guvenlik.KimlikHatasiIsleyici;
import com.java.perde.ortak.guvenlik.TokenYetkiDonusturucu;
import com.java.perde.ortak.guvenlik.YetkiHatasiIsleyici;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Bildirimleri, hareketleri ve Telegram bağlamayı kim kullanır? Servisler sahte, güvenlik ayarı gerçektir. */
@WebMvcTest({BildirimController.class, SistemHareketiController.class, TelegramBaglantiController.class})
@Import({SecurityConfig.class, JwtConfig.class, KimlikHatasiIsleyici.class, YetkiHatasiIsleyici.class, TokenYetkiDonusturucu.class,
        BildirimControllerTest.GuvenligiAc.class})
@TestPropertySource(properties = "jwt.anahtar=yalniz-test-icin-otuz-iki-karakterlik-anahtar")
class BildirimControllerTest {

    // @WebMvcTest güvenliği kendiliğinden açmaz; uygulamadaki gibi çalışması için burada açılır
    @EnableWebSecurity
    static class GuvenligiAc {
    }

    private MockMvc mockMvc;
    @MockitoBean
    private BildirimService bildirimService;
    @MockitoBean
    private SistemHareketiService hareketService;
    @MockitoBean
    private TelegramBaglantiService baglantiService;

    @BeforeEach
    void hazirla(@Autowired WebApplicationContext uygulama) {
        mockMvc = MockMvcBuilders.webAppContextSetup(uygulama).apply(springSecurity()).build();
    }

    @Test
    void herkesYalnizKendiBildiriminiIster() throws Exception {
        mockMvc.perform(get("/api/bildirimler")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/bildirimler?oncekiId=90").with(kisi(4L, "ROLE_TERZI", "TERZI"))).andExpect(status().isOk());
        mockMvc.perform(put("/api/bildirimler/9/okundu").with(kisi(4L, "ROLE_TERZI", "TERZI")))
                .andExpect(status().isNoContent());

        verify(bildirimService).listele(4L, "TERZI", 90L); // Kişi token'dan gelir
        verify(bildirimService).okunduYap(4L, 9L);
    }

    @Test
    void hareketleriYalnizPatronKendiDukkanindaGorur() throws Exception {
        mockMvc.perform(get("/api/sistem-hareketleri").with(kisi(4L, "ROLE_TERZI", "TERZI"))).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/sistem-hareketleri").with(kisi(3L, "ROLE_ELEMAN,YETKI_SIPARIS_OLUSTURMA", "ELEMAN")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(hareketService);

        mockMvc.perform(get("/api/sistem-hareketleri").with(kisi(1L, "ROLE_PATRON", "PATRON"))).andExpect(status().isOk());

        verify(hareketService).listele(5L, null); // Dükkan token'dan gelir
    }

    @Test
    void telegramiMusteriKaydedebilenBaglar() throws Exception {
        when(baglantiService.durum(5L, 7L)).thenReturn(new TelegramDurumuResponse(false, false));

        mockMvc.perform(post("/api/musteri/7/telegram").with(kisi(4L, "ROLE_TERZI", "TERZI"))).andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/musteri/7/telegram").with(kisi(3L, "ROLE_ELEMAN", "ELEMAN"))).andExpect(status().isForbidden());
        verifyNoInteractions(baglantiService);

        mockMvc.perform(get("/api/musteri/7/telegram").with(kisi(3L, "ROLE_ELEMAN,YETKI_SIPARIS_OLUSTURMA", "ELEMAN")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/musteri/7/telegram").with(kisi(1L, "ROLE_PATRON", "PATRON"))).andExpect(status().isCreated());

        verify(baglantiService).olustur(5L, 7L);
    }

    // Token'ı uygulamadaki alanlarla kurar: sub kişi, dukkanId 5
    private static RequestPostProcessor kisi(Long id, String yetkiler, String rol) {
        return jwt().jwt(token -> token.subject(id.toString()).claim("dukkanId", 5L).claim("rol", rol))
                .authorities(AuthorityUtils.commaSeparatedStringToAuthorityList(yetkiler));
    }

}
