package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.response.GorselIcerigi;
import com.java.perde.katalog.enums.GorselBoyutu;
import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.service.KatalogGorseliService;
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
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Kim fotoğraf yükler, siler, görür? Veritabanı gerekmez: servis sahtedir, güvenlik ayarı gerçektir. */
@WebMvcTest({KumasGorseliController.class, StorJaluziGorseliController.class, KornisGorseliController.class})
@Import({SecurityConfig.class, JwtConfig.class, KimlikHatasiIsleyici.class, YetkiHatasiIsleyici.class, TokenYetkiDonusturucu.class,
        KatalogGorseliControllerTest.GuvenligiAc.class})
@TestPropertySource(properties = "jwt.anahtar=yalniz-test-icin-otuz-iki-karakterlik-anahtar")
class KatalogGorseliControllerTest {

    private static final String ADRES = "/api/katalog/kumaslar/5/gorsel";
    private static final byte[] VERI = {1, 2, 3};

    // @WebMvcTest güvenliği kendiliğinden açmaz; uygulamadaki gibi çalışması için burada açılır
    @EnableWebSecurity
    static class GuvenligiAc {
    }

    private MockMvc mockMvc;
    @MockitoBean
    private KatalogGorseliService<Kumas> servis;
    @MockitoBean
    private KatalogGorseliService<StorJaluziModeli> storServisi;
    @MockitoBean
    private KatalogGorseliService<KornisModeli> kornisServisi;

    @BeforeEach
    void hazirla(@Autowired WebApplicationContext uygulama) {
        // springSecurity(): istekler gerçek güvenlik filtrelerinden geçer
        mockMvc = MockMvcBuilders.webAppContextSetup(uygulama).apply(springSecurity()).build();
    }

    // 1 numaralı dükkanda, verilen yetkilerle giriş yapmış kullanıcı
    private static RequestPostProcessor giris(String... yetkiler) {
        return jwt().jwt(j -> j.claim("dukkanId", 1L)).authorities(AuthorityUtils.createAuthorityList(yetkiler));
    }

    private static MockMultipartHttpServletRequestBuilder yukleme() {
        return multipart(HttpMethod.PUT, ADRES)
                .file(new MockMultipartFile("buyuk", VERI))
                .file(new MockMultipartFile("kucuk", VERI));
    }

    @Test
    void patronYuklerVeSiler() throws Exception {
        mockMvc.perform(yukleme().with(giris("ROLE_PATRON"))).andExpect(status().isNoContent());
        verify(servis).kaydet(1L, 5L, VERI, VERI);
        mockMvc.perform(delete(ADRES).with(giris("ROLE_PATRON"))).andExpect(status().isNoContent());
        verify(servis).sil(1L, 5L);
    }

    @Test
    void elemanYukleyemezVeSilemez() throws Exception {
        RequestPostProcessor eleman = giris("ROLE_ELEMAN", "YETKI_SIPARIS_OLUSTURMA");
        mockMvc.perform(yukleme().with(eleman)).andExpect(status().isForbidden());
        mockMvc.perform(delete(ADRES).with(eleman)).andExpect(status().isForbidden());
        verifyNoInteractions(servis);
    }

    @Test
    void siparisAcanElemanFotografiGorur() throws Exception {
        when(servis.getir(1L, 5L, GorselBoyutu.KUCUK)).thenReturn(new GorselIcerigi("image/jpeg", VERI));
        mockMvc.perform(get(ADRES).with(giris("ROLE_ELEMAN", "YETKI_SIPARIS_OLUSTURMA")))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(content().bytes(VERI));
    }

    @Test
    void yetkisizElemanVeGirisYapmayanGoremez() throws Exception {
        mockMvc.perform(get(ADRES).with(giris("ROLE_ELEMAN"))).andExpect(status().isForbidden());
        mockMvc.perform(get(ADRES)).andExpect(status().isUnauthorized());
        verifyNoInteractions(servis);
    }

    // Her adres kendi türünün servisine gitmeli ve aynı yetki kuralı üçünde de geçerli olmalı
    @Test
    void storVeKornisAdresleriKendiServisineGider() throws Exception {
        mockMvc.perform(delete("/api/katalog/stor-jaluzi-modelleri/6/gorsel").with(giris("ROLE_PATRON")))
                .andExpect(status().isNoContent());
        verify(storServisi).sil(1L, 6L);
        mockMvc.perform(delete("/api/katalog/kornis-modelleri/7/gorsel").with(giris("ROLE_PATRON")))
                .andExpect(status().isNoContent());
        verify(kornisServisi).sil(1L, 7L);
        verifyNoInteractions(servis);
    }

    @Test
    void elemanStorVeKornisFotografiSilemez() throws Exception {
        RequestPostProcessor eleman = giris("ROLE_ELEMAN", "YETKI_SIPARIS_OLUSTURMA");
        mockMvc.perform(delete("/api/katalog/stor-jaluzi-modelleri/6/gorsel").with(eleman)).andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/katalog/kornis-modelleri/7/gorsel").with(eleman)).andExpect(status().isForbidden());
        verifyNoInteractions(storServisi, kornisServisi);
    }

    @Test
    void eksikDosya400Doner() throws Exception {
        mockMvc.perform(multipart(HttpMethod.PUT, ADRES).file(new MockMultipartFile("buyuk", VERI))
                .with(giris("ROLE_PATRON"))).andExpect(status().isBadRequest());
        verify(servis, never()).kaydet(any(), any(), any(), any());
    }

}
