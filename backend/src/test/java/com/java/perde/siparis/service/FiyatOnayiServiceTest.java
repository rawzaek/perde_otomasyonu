package com.java.perde.siparis.service;

import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.FiyatOnaySonucu;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.olay.MusteriFiyatiReddetti;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.service.impl.FiyatOnayiServiceImpl;
import com.java.perde.uyelik.entity.Musteri;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Müşterinin Telegram'dan verdiği fiyat cevabının hangi durumda sayıldığı. Veritabanı gerekmez. */
class FiyatOnayiServiceTest {

    private static final Long DUKKAN = 5L;
    private static final Long SIPARIS = 42L;
    private static final long SOHBET = 777L;
    private static final BigDecimal FIYAT = new BigDecimal("8500");

    private final SiparisService siparisService = mock(SiparisService.class);
    private final ApplicationEventPublisher yayinlayici = mock(ApplicationEventPublisher.class);
    private final FiyatOnayiService servis = new FiyatOnayiServiceImpl(siparisService, yayinlayici);
    private final Siparis siparis = new Siparis();

    @BeforeEach
    void hazirla() {
        Musteri musteri = new Musteri();
        musteri.setTelegramSohbetId(SOHBET);
        siparis.setMusteri(musteri);
        siparis.setDurum(SiparisDurumKodu.ONAY_BEKLIYOR);
        siparis.setTahminiUcret(new BigDecimal("8500.00"));
        when(siparisService.dukkaninSiparisiniKilitle(DUKKAN, SIPARIS)).thenReturn(siparis);
    }

    @Test
    void onaylayincaHazirlaniyoraGecer() {
        assertEquals(FiyatOnaySonucu.ONAYLANDI, servis.cevapla(DUKKAN, SIPARIS, SOHBET, FIYAT, true));

        assertEquals(SiparisDurumKodu.HAZIRLANIYOR, siparis.getDurum());
        ArgumentCaptor<SiparisDurumuDegisti> olay = ArgumentCaptor.forClass(SiparisDurumuDegisti.class);
        verify(yayinlayici).publishEvent(olay.capture());
        assertEquals(SiparisDurumKodu.HAZIRLANIYOR, olay.getValue().yeniDurum());
        assertNull(olay.getValue().degistirenCalisanId());
    }

    @Test
    void onaylamayincaDurumDegismezDukkanaHaberGider() {
        assertEquals(FiyatOnaySonucu.REDDEDILDI, servis.cevapla(DUKKAN, SIPARIS, SOHBET, FIYAT, false));

        assertEquals(SiparisDurumKodu.ONAY_BEKLIYOR, siparis.getDurum());
        verify(yayinlayici).publishEvent((Object) new MusteriFiyatiReddetti(SIPARIS, DUKKAN));
    }

    @Test
    void eskiMesajdakiFiyatOnaylanamaz() {
        siparis.setTahminiUcret(new BigDecimal("9000.00"));

        assertEquals(FiyatOnaySonucu.FIYAT_DEGISTI, servis.cevapla(DUKKAN, SIPARIS, SOHBET, FIYAT, true));

        degismedi(SiparisDurumKodu.ONAY_BEKLIYOR);
    }

    @Test
    void dukkanOnayladiysaYaDaIptalEttiyseCevapSayilmaz() {
        siparis.setDurum(SiparisDurumKodu.HAZIRLANIYOR);
        assertEquals(FiyatOnaySonucu.ONAY_BEKLEMIYOR, servis.cevapla(DUKKAN, SIPARIS, SOHBET, FIYAT, true));
        degismedi(SiparisDurumKodu.HAZIRLANIYOR);

        siparis.setDurum(SiparisDurumKodu.IPTAL_EDILDI);
        assertEquals(FiyatOnaySonucu.ONAY_BEKLEMIYOR, servis.cevapla(DUKKAN, SIPARIS, SOHBET, FIYAT, true));
        degismedi(SiparisDurumKodu.IPTAL_EDILDI);
    }

    @Test
    void baskasininSiparisiOnaylanamaz() {
        assertThrows(KayitBulunamadiException.class, () -> servis.cevapla(DUKKAN, SIPARIS, 888L, FIYAT, true));
        siparis.getMusteri().setTelegramSohbetId(null); // Bağlantı kaldırılmış
        assertThrows(KayitBulunamadiException.class, () -> servis.cevapla(DUKKAN, SIPARIS, SOHBET, FIYAT, true));

        degismedi(SiparisDurumKodu.ONAY_BEKLIYOR);
    }

    private void degismedi(SiparisDurumKodu durum) {
        assertEquals(durum, siparis.getDurum());
        verifyNoInteractions(yayinlayici);
    }

}
