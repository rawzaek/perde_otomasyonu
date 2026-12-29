package com.java.perde.bildirim.olay;

import com.java.perde.bildirim.mesaj.BildirimMesaji;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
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

import java.time.Instant;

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

        mesajGitti("tadilat siparişiniz alındı.");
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

    @ParameterizedTest
    @EnumSource(value = SiparisDurumKodu.class, mode = EnumSource.Mode.EXCLUDE,
            names = {"MONTAJ_BEKLIYOR", "DUKKANDAN_TESLIM_BEKLIYOR", "TESLIM_EDILDI"})
    void digerDurumlardaMusteriyeYazilmaz(SiparisDurumKodu yeniDurum) {
        dinleyici.siparisDurumuDegisti(durum(yeniDurum));

        verifyNoInteractions(yayinlayici);
    }

    private void mesajGitti(String haber) {
        verify(yayinlayici).publishEvent((Object) new BildirimMesaji("Ayşe Yılmaz", 777L,
                "Örnek Perde: Merhaba Ayşe Yılmaz, 42 numaralı " + haber));
    }

    private static SiparisDurumuDegisti durum(SiparisDurumKodu yeniDurum) {
        return new SiparisDurumuDegisti(42L, 5L, SiparisDurumKodu.HAZIRLANIYOR, yeniDurum, 3L, Instant.now());
    }

}
