package com.java.perde.bildirim.olay;

import com.java.perde.bildirim.entity.Bildirim;
import com.java.perde.bildirim.mesaj.BildirimMesaji;
import com.java.perde.bildirim.repository.BildirimRepository;
import com.java.perde.bildirim.service.impl.BildirimServiceImpl;
import com.java.perde.odeme.enums.OdemeYontemi;
import com.java.perde.odeme.olay.IbanReddedildi;
import com.java.perde.odeme.olay.IbanTeyitBekliyor;
import com.java.perde.odeme.olay.OdemeAlindi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.olay.FabrikaIptaliBekliyor;
import com.java.perde.siparis.olay.FabrikaIptaliBildirildi;
import com.java.perde.siparis.olay.MusteriFiyatiReddetti;
import com.java.perde.siparis.olay.SahaIsiVerildi;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.olay.SiparisOlusturuldu;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uretim.olay.DikisTalebiGeriCekildi;
import com.java.perde.uretim.olay.DikisTalebiGonderildi;
import com.java.perde.uretim.olay.DikisTalebiKabulEdildi;
import com.java.perde.uretim.olay.DikisTalebiTamamlandi;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.olay.TerziDukkanaBaglandi;
import com.java.perde.uyelik.service.CalisanService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Hangi olayda kime ne yazıldığı. Veritabanı gerekmez: repository ve diğer modüllerin servisleri sahtedir (mock). */
class BildirimDinleyiciTest {

    private static final Long DUKKAN = 5L;
    private static final Long SIPARIS = 42L;

    private final BildirimRepository bildirimRepository = mock(BildirimRepository.class);
    private final SiparisService siparisService = mock(SiparisService.class);
    private final CalisanService calisanService = mock(CalisanService.class);
    private final ApplicationEventPublisher olayYayinlayici = mock(ApplicationEventPublisher.class);
    private final BildirimDinleyici dinleyici = new BildirimDinleyici(
            new BildirimServiceImpl(bildirimRepository, olayYayinlayici), siparisService, calisanService);

    private final Patron patron = kisi(new Patron(), 1L, "Pelin");
    private final Patron ikinciPatron = kisi(new Patron(), 2L, "Okan");
    private final Eleman eleman = kisi(new Eleman(), 3L, "Emre");
    private final Terzi terzi = kisi(new Terzi(), 4L, "Tülay");
    private final Siparis siparis = new Siparis();

    @BeforeEach
    void hazirla() {
        Dukkan dukkan = new Dukkan();
        dukkan.setAd("Işık Perde");
        Musteri musteri = new Musteri();
        musteri.setAd("Ayşe");
        musteri.setSoyad("Yılmaz");
        ReflectionTestUtils.setField(siparis, "id", SIPARIS);
        siparis.setDukkan(dukkan);
        siparis.setMusteri(musteri);
        when(siparisService.dukkaninSiparisiniGetir(DUKKAN, SIPARIS)).thenReturn(siparis);
        when(calisanService.dukkaninPatronlari(DUKKAN)).thenReturn(List.of(patron, ikinciPatron));
        when(calisanService.calisanGetir(4L)).thenReturn(terzi);
    }

    @AfterEach
    void cikisYap() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void durumDegisinceDegistirenHaricIlgililereGider() {
        siparis.setOlcuyuAlan(eleman);

        dinleyici.siparisDurumuDegisti(durumDegisti(patron.getId()));

        assertEquals(List.of(ikinciPatron, eleman), alicilar());
        assertEquals("42 numaralı sipariş (Ayşe Yılmaz): Hazırlanıyor", yazilanlar().get(0).getMetin());
        assertEquals(siparis, yazilanlar().get(0).getSiparis());
        assertFalse(yazilanlar().get(0).isOkundu());
    }

    @Test
    void musterininFiyatCevabiIlgililereGider() {
        siparis.setOlcuyuAlan(eleman);

        dinleyici.siparisDurumuDegisti(durumDegisti(null));
        dinleyici.musteriFiyatiReddetti(new MusteriFiyatiReddetti(SIPARIS, DUKKAN));

        assertEquals(List.of(patron, ikinciPatron, eleman, patron, ikinciPatron, eleman), alicilar());
        assertEquals("Müşteri fiyatı Telegram'dan onayladı, 42 numaralı sipariş (Ayşe Yılmaz): Hazırlanıyor",
                yazilanlar().get(0).getMetin());
        assertEquals("Müşteri fiyatı onaylamadı, arayın: 42 numaralı sipariş (Ayşe Yılmaz)",
                yazilanlar().get(3).getMetin());
    }

    @Test
    void isVerilenKisiyeGider() {
        when(calisanService.calisanGetir(3L)).thenReturn(eleman);

        dinleyici.sahaIsiVerildi(new SahaIsiVerildi(SIPARIS, DUKKAN, SahaIsiTuru.OLCU, 3L, Instant.parse("2027-01-03T11:00:00Z")));
        dinleyici.sahaIsiVerildi(new SahaIsiVerildi(SIPARIS, DUKKAN, SahaIsiTuru.MONTAJ, 3L, null));

        assertEquals(List.of(eleman, eleman), alicilar());
        assertEquals("Size ölçü işi verildi: 42 numaralı sipariş (Ayşe Yılmaz), randevu 3 Ocak Pazar, saat 14:00",
                yazilanlar().get(0).getMetin());
        assertEquals("Size montaj işi verildi: 42 numaralı sipariş (Ayşe Yılmaz), randevu henüz verilmedi",
                yazilanlar().get(1).getMetin());
    }

    @Test
    void olcuyuAlanPatronaIkiKezGitmez() {
        siparis.setOlcuyuAlan(ikinciPatron);

        dinleyici.siparisDurumuDegisti(durumDegisti(eleman.getId()));

        assertEquals(List.of(patron, ikinciPatron), alicilar());
    }

    @Test
    void dikisTalebiSadeceSecilenTerzilereGider() {
        dinleyici.dikisTalebiGonderildi(new DikisTalebiGonderildi(9L, SIPARIS, DUKKAN, List.of(4L), true));

        assertEquals(List.of(terzi), alicilar());
        assertEquals("Işık Perde size yeni bir tadilat işi gönderdi (42 numaralı sipariş)", yazilanlar().get(0).getMetin());
    }

    @Test
    void terziIsiAlincaPatronlaraGider() {
        dinleyici.dikisTalebiKabulEdildi(new DikisTalebiKabulEdildi(9L, SIPARIS, DUKKAN, 4L));

        assertEquals(List.of(patron, ikinciPatron), alicilar());
    }

    @Test
    void odemeyiAlanPatronaKendiIslemiBildirilmez() {
        girisYap(patron.getId());

        dinleyici.odemeAlindi(new OdemeAlindi(DUKKAN, SIPARIS, 7L, new BigDecimal("1500.50"), OdemeYontemi.NAKIT));

        assertEquals(List.of(ikinciPatron), alicilar());
        assertEquals("1.500,5 TL ödeme alındı: 42 numaralı sipariş (Ayşe Yılmaz)", yazilanlar().get(0).getMetin());
    }

    @Test
    void ibanTeyidiButunPatronlaraGider() {
        girisYap(patron.getId());

        dinleyici.ibanTeyitBekliyor(new IbanTeyitBekliyor(DUKKAN, SIPARIS, 7L, new BigDecimal("1000.00")));

        assertEquals(List.of(patron, ikinciPatron), alicilar());
    }

    @Test
    void yeniSiparisAcanHaricPatronlaraGider() {
        girisYap(patron.getId());

        dinleyici.siparisOlusturuldu(new SiparisOlusturuldu(SIPARIS, DUKKAN, true));

        assertEquals(List.of(ikinciPatron), alicilar());
        assertEquals("Yeni tadilat siparişi: 42 numaralı sipariş (Ayşe Yılmaz)", yazilanlar().get(0).getMetin());
    }

    @Test
    void fabrikayaBildirilecekIptalIptalEdenPatronaDaGider() {
        girisYap(patron.getId());

        dinleyici.fabrikaIptaliBekliyor(new FabrikaIptaliBekliyor(SIPARIS, DUKKAN));

        assertEquals(List.of(patron, ikinciPatron), alicilar());
        assertEquals("Sipariş iptal edildi, fabrikaya bildirilmesi gerekiyor: 42 numaralı sipariş (Ayşe Yılmaz)",
                yazilanlar().get(0).getMetin());
    }

    @Test
    void iptaliFabrikayaBildirenPatronaKendiIslemiBildirilmez() {
        girisYap(patron.getId());

        dinleyici.fabrikaIptaliBildirildi(new FabrikaIptaliBildirildi(SIPARIS, DUKKAN, "Zeren Kumaş"));

        assertEquals(List.of(ikinciPatron), alicilar());
        assertEquals("Sipariş iptali fabrikaya bildirildi (Zeren Kumaş): 42 numaralı sipariş (Ayşe Yılmaz)",
                yazilanlar().get(0).getMetin());
    }

    @Test
    void dikisBitinceButunPatronlaraGider() {
        dinleyici.dikisTalebiTamamlandi(new DikisTalebiTamamlandi(9L, SIPARIS, DUKKAN, 4L));

        assertEquals(List.of(patron, ikinciPatron), alicilar());
        assertEquals("Tülay Test dikiş işini bitirdi: 42 numaralı sipariş (Ayşe Yılmaz)", yazilanlar().get(0).getMetin());
    }

    @Test
    void geriCekilenTalepTerzilereBildirilir() {
        dinleyici.dikisTalebiGeriCekildi(new DikisTalebiGeriCekildi(9L, SIPARIS, DUKKAN, List.of(4L), false));

        assertEquals(List.of(terzi), alicilar());
        assertEquals("Işık Perde dikiş işini geri çekti (42 numaralı sipariş)", yazilanlar().get(0).getMetin());
    }

    @Test
    void reddedilenIbanOdemeyiGirenCalisanaDaGider() {
        girisYap(patron.getId());
        when(calisanService.calisanGetir(3L)).thenReturn(eleman);

        dinleyici.ibanReddedildi(new IbanReddedildi(DUKKAN, SIPARIS, 7L, new BigDecimal("1000.00"), 3L));

        assertEquals(List.of(ikinciPatron, eleman), alicilar());
    }

    @Test
    void terziBaglanincaSiparissizBildirimGider() {
        dinleyici.terziDukkanaBaglandi(new TerziDukkanaBaglandi(4L, DUKKAN));

        assertEquals(List.of(patron, ikinciPatron), alicilar());
        assertNull(yazilanlar().get(0).getSiparis());
    }

    @Test
    void herBildirimIcinGonderilecekMesajDuyurulur() {
        patron.setTelegramSohbetId(777L);

        dinleyici.terziDukkanaBaglandi(new TerziDukkanaBaglandi(4L, DUKKAN));

        String metin = "Terzi Tülay Test dükkanınıza bağlandı";
        verify(olayYayinlayici).publishEvent(new BildirimMesaji("Pelin Test", 777L, metin));
        verify(olayYayinlayici).publishEvent(new BildirimMesaji("Okan Test", null, metin)); // Telegram'ı bağlı değil
    }

    // ------------------------------------------------------------------ Yardımcılar

    private static SiparisDurumuDegisti durumDegisti(Long degistirenId) {
        return new SiparisDurumuDegisti(SIPARIS, DUKKAN, SiparisDurumKodu.ONAY_BEKLIYOR,
                SiparisDurumKodu.HAZIRLANIYOR, degistirenId, Instant.now());
    }

    private List<Bildirim> yazilanlar() {
        ArgumentCaptor<Bildirim> yakalanan = ArgumentCaptor.forClass(Bildirim.class);
        verify(bildirimRepository, atLeast(1)).save(yakalanan.capture());
        return yakalanan.getAllValues();
    }

    private List<Calisan> alicilar() {
        return yazilanlar().stream().map(Bildirim::getAlici).toList();
    }

    private static void girisYap(Long calisanId) {
        Jwt token = Jwt.withTokenValue("t").header("alg", "none").subject(String.valueOf(calisanId)).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token));
    }

    private static <T extends Calisan> T kisi(T kisi, Long id, String ad) {
        ReflectionTestUtils.setField(kisi, "id", id); // id'yi normalde veritabanı verir
        kisi.setAd(ad);
        kisi.setSoyad("Test");
        return kisi;
    }

}
