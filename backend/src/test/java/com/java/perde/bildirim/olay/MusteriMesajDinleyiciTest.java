package com.java.perde.bildirim.olay;

import com.java.perde.bildirim.mesaj.BildirimMesaji;
import com.java.perde.odeme.enums.OdemeYontemi;
import com.java.perde.odeme.olay.OdemeAlindi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.olay.OnaydakiFiyatDegisti;
import com.java.perde.siparis.olay.RandevuVerildi;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.olay.SiparisOlusturuldu;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Musteri;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Müşteriye hangi durumda ne yazıldığı. Veritabanı ve Telegram gerekmez. */
class MusteriMesajDinleyiciTest {

    private final SiparisService siparisService = mock(SiparisService.class);
    private final ApplicationEventPublisher yayinlayici = mock(ApplicationEventPublisher.class);
    private final MusteriMesajDinleyici dinleyici = new MusteriMesajDinleyici(siparisService, yayinlayici);

    @BeforeEach
    void hazirla() {
        Dukkan dukkan = new Dukkan();
        dukkan.setAd("Örnek Perde");
        Musteri musteri = new Musteri();
        musteri.setAd("Ayşe");
        musteri.setSoyad("Yılmaz");
        musteri.setTelegramSohbetId(777L);
        Siparis siparis = new Siparis();
        siparis.setDukkan(dukkan);
        siparis.setMusteri(musteri);
        siparis.setTahminiUcret(new BigDecimal("8500.00"));
        when(siparisService.dukkaninSiparisiniGetir(5L, 42L)).thenReturn(siparis);
    }

    @Test
    void siparisAcilincaMusteriyeYazilir() {
        dinleyici.siparisOlusturuldu(new SiparisOlusturuldu(42L, 5L, false));

        mesajGitti("siparişiniz alındı.");
    }

    @Test
    void tadilatAcilincaTadilatOlduguYazilir() {
        dinleyici.siparisOlusturuldu(new SiparisOlusturuldu(42L, 5L, true));

        fiyatSoruldu("tadilat siparişiniz alındı. Fiyatı 8.500 TL. Onaylıyor musunuz?");
    }

    @Test
    void onayaGelinceFiyatButonlarlaSorulur() {
        dinleyici.siparisDurumuDegisti(durum(SiparisDurumKodu.ONAY_BEKLIYOR));

        fiyatSoruldu("siparişinizin fiyatı 8.500 TL. Onaylıyor musunuz?");
    }

    @Test
    void onaydakiFiyatDegisinceYenidenSorulur() {
        dinleyici.onaydakiFiyatDegisti(new OnaydakiFiyatDegisti(42L, 5L));

        fiyatSoruldu("siparişinizin fiyatı değişti. Yeni fiyat 8.500 TL. Onaylıyor musunuz?");
    }

    @Test
    void montajaHazirOluncaYazilir() {
        dinleyici.siparisDurumuDegisti(durum(SiparisDurumKodu.MONTAJ_BEKLIYOR));

        mesajGitti("siparişiniz montaja hazır.");
    }

    @Test
    void dukkandanTeslimeHazirOluncaYazilir() {
        dinleyici.siparisDurumuDegisti(durum(SiparisDurumKodu.DUKKANDAN_TESLIM_BEKLIYOR));

        mesajGitti("siparişiniz hazır, dükkandan teslim alabilirsiniz.");
    }

    @Test
    void teslimEdilinceYazilir() {
        dinleyici.siparisDurumuDegisti(durum(SiparisDurumKodu.TESLIM_EDILDI));

        mesajGitti("siparişiniz teslim edildi. Bizi tercih ettiğiniz için teşekkür ederiz.");
    }

    @Test
    void iptalEdilinceYazilir() {
        dinleyici.siparisDurumuDegisti(durum(SiparisDurumKodu.IPTAL_EDILDI));

        mesajGitti("siparişiniz iptal edildi. Sorunuz varsa dükkanımızı arayabilirsiniz.");
    }

    @Test
    void randevuTurkiyeSaatiyleYazilir() {
        dinleyici.randevuVerildi(new RandevuVerildi(42L, 5L, SahaIsiTuru.OLCU, Instant.parse("2027-01-03T11:00:00Z"), false));

        mesajGitti("siparişinizin ölçü randevusu verildi: 3 Ocak Pazar, saat 14:00.");
    }

    @Test
    void randevuDegisinceDegistigiYazilir() {
        dinleyici.randevuVerildi(new RandevuVerildi(42L, 5L, SahaIsiTuru.MONTAJ, Instant.parse("2027-01-04T21:30:00Z"), true));

        mesajGitti("siparişinizin montaj randevusu değişti. Yeni randevu: 5 Ocak Salı, saat 00:30.");
    }

    @Test
    void odemeAlinincaTutarYazilir() {
        dinleyici.odemeAlindi(new OdemeAlindi(5L, 42L, 9L, new BigDecimal("2000.00"), OdemeYontemi.NAKIT));

        mesajGitti("siparişiniz için 2.000 TL ödemeniz alındı. Teşekkür ederiz.");
    }

    @ParameterizedTest
    @EnumSource(value = SiparisDurumKodu.class, mode = EnumSource.Mode.EXCLUDE,
            names = {"ONAY_BEKLIYOR", "MONTAJ_BEKLIYOR", "DUKKANDAN_TESLIM_BEKLIYOR", "TESLIM_EDILDI", "IPTAL_EDILDI"})
    void digerDurumlardaMusteriyeYazilmaz(SiparisDurumKodu yeniDurum) {
        dinleyici.siparisDurumuDegisti(durum(yeniDurum));

        verifyNoInteractions(yayinlayici);
    }

    private void mesajGitti(String haber) {
        verify(yayinlayici).publishEvent((Object) new BildirimMesaji("Ayşe Yılmaz", 777L,
                "Örnek Perde: Merhaba Ayşe Yılmaz, 42 numaralı " + haber));
    }

    private void fiyatSoruldu(String haber) {
        verify(yayinlayici).publishEvent((Object) new BildirimMesaji("Ayşe Yılmaz", 777L,
                "Örnek Perde: Merhaba Ayşe Yılmaz, 42 numaralı " + haber,
                List.of(new BildirimMesaji.Buton("Onaylıyorum", "fiyat:evet:5:42:8500.00"),
                        new BildirimMesaji.Buton("Onaylamıyorum", "fiyat:hayir:5:42:8500.00"))));
    }

    private static SiparisDurumuDegisti durum(SiparisDurumKodu yeniDurum) {
        return new SiparisDurumuDegisti(42L, 5L, SiparisDurumKodu.HAZIRLANIYOR, yeniDurum, 3L, Instant.now());
    }

}
