package com.java.perde.bildirim.olay;

import com.java.perde.bildirim.service.SistemHareketiService;
import com.java.perde.odeme.enums.OdemeYontemi;
import com.java.perde.odeme.olay.OdemeAlindi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.olay.TerziDukkanaBaglandi;
import com.java.perde.uyelik.service.TerziDukkanService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** "Kim ne yaptı" kaydında kişinin ve açıklamanın doğru yazıldığı. Veritabanı gerekmez. */
class SistemHareketiDinleyiciTest {

    private static final Long DUKKAN = 5L;
    private static final Long SIPARIS = 42L;

    private final SistemHareketiService hareketService = mock(SistemHareketiService.class);
    private final SiparisService siparisService = mock(SiparisService.class);
    private final TerziDukkanService terziDukkanService = mock(TerziDukkanService.class);
    private final SistemHareketiDinleyici dinleyici =
            new SistemHareketiDinleyici(hareketService, siparisService, terziDukkanService);

    private final Dukkan dukkan = new Dukkan();
    private final Siparis siparis = new Siparis();

    @BeforeEach
    void hazirla() {
        siparis.setDukkan(dukkan);
        when(siparisService.dukkaninSiparisiniGetir(DUKKAN, SIPARIS)).thenReturn(siparis);
        when(terziDukkanService.terzininDukkaniniGetir(4L, DUKKAN)).thenReturn(dukkan);
    }

    @AfterEach
    void cikisYap() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void durumDegisikligindeEskiVeYeniDurumYazilir() {
        dinleyici.siparisDurumuDegisti(new SiparisDurumuDegisti(SIPARIS, DUKKAN, SiparisDurumKodu.TALEP_ALINDI,
                SiparisDurumKodu.OLCU_BEKLIYOR, 3L, Instant.now()));

        verify(hareketService).kaydet(dukkan, 3L, siparis, "Sipariş durumu değişti: Talep alındı → Ölçü bekliyor");
    }

    @Test
    void musteriOnaylayincaBuYazilir() {
        dinleyici.siparisDurumuDegisti(new SiparisDurumuDegisti(SIPARIS, DUKKAN, SiparisDurumKodu.ONAY_BEKLIYOR,
                SiparisDurumKodu.HAZIRLANIYOR, null, Instant.now()));

        verify(hareketService).kaydet(dukkan, null, siparis,
                "Müşteri fiyatı Telegram'dan onayladı: Onay bekliyor → Hazırlanıyor");
    }

    @Test
    void odemedeYapanGirisYapanKisidir() {
        Jwt token = Jwt.withTokenValue("t").header("alg", "none").subject("1").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token));

        dinleyici.odemeAlindi(new OdemeAlindi(DUKKAN, SIPARIS, 7L, new BigDecimal("1000.00"), OdemeYontemi.IBAN));

        verify(hareketService).kaydet(dukkan, 1L, siparis, "1.000 TL IBAN ödemesi teyit edildi");
    }

    @Test
    void girisYapanYoksaIslemiSistemYapmisSayilir() {
        dinleyici.odemeAlindi(new OdemeAlindi(DUKKAN, SIPARIS, 7L, new BigDecimal("250"), OdemeYontemi.NAKIT));

        verify(hareketService).kaydet(dukkan, null, siparis, "250 TL ödeme alındı");
    }

    @Test
    void terziBaglanincaYapanTerzidir() {
        dinleyici.terziDukkanaBaglandi(new TerziDukkanaBaglandi(4L, DUKKAN));

        verify(hareketService).kaydet(dukkan, 4L, null, "Terzi dükkana bağlandı");
    }

}
