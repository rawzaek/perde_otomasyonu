package com.java.perde.siparis.service;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.dto.request.OlcuKaydetRequest;
import com.java.perde.siparis.dto.response.SahaIsiResponse;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.SahaIsi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.mapper.SiparisMapper;
import com.java.perde.siparis.olay.RandevuVerildi;
import com.java.perde.siparis.olay.SahaIsiVerildi;
import com.java.perde.siparis.repository.SahaIsiRepository;
import com.java.perde.siparis.repository.SiparisKalemiRepository;
import com.java.perde.siparis.repository.SiparisRepository;
import com.java.perde.siparis.service.impl.SahaIsiServiceImpl;
import com.java.perde.siparis.service.impl.SiparisServiceImpl;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.service.CalisanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/** Ölçüye ve montaja kimin gideceği kuralları. Veritabanı gerekmez: repository ve diğer servisler sahte (mock) nesnelerdir. */
class SahaIsiServiceTest {

    private static final Long DUKKAN = 1L;
    private static final Long SIPARIS = 42L;
    private static final Long PATRON = 3L;
    private static final Long AHMET = 5L;
    private static final Long MERVE = 6L;

    private final SahaIsiRepository isler = mock(SahaIsiRepository.class);
    private final SiparisService siparisService = mock(SiparisService.class);
    private final CalisanService calisanService = mock(CalisanService.class);
    private final ApplicationEventPublisher yayinlayici = mock(ApplicationEventPublisher.class);
    private final SahaIsiServiceImpl servis =
            new SahaIsiServiceImpl(isler, siparisService, calisanService, new SiparisMapper(), yayinlayici);

    private final Siparis siparis = new Siparis();
    private final Eleman ahmet = eleman(AHMET, "Ahmet", Yetki.OLCU_GIRME_DUZENLEME);
    private final Eleman merve = eleman(MERVE, "Merve", Yetki.OLCU_GIRME_DUZENLEME, Yetki.TESLIM_VE_MONTAJ);

    private static Eleman eleman(Long id, String ad, Yetki... yetkiler) {
        Eleman eleman = new Eleman();
        ReflectionTestUtils.setField(eleman, "id", id); // id'yi normalde veritabanı verir
        eleman.setAd(ad);
        eleman.setSoyad("Yılmaz");
        eleman.setYetkiler(Set.of(yetkiler));
        return eleman;
    }

    @BeforeEach
    void hazirla() {
        siparis.setDurum(SiparisDurumKodu.OLCU_BEKLIYOR);
        Patron patron = new Patron();
        ReflectionTestUtils.setField(patron, "id", PATRON);
        when(siparisService.dukkaninSiparisiniKilitle(DUKKAN, SIPARIS)).thenReturn(siparis);
        when(calisanService.dukkaninCalisaniniGetir(DUKKAN, PATRON)).thenReturn(patron);
        when(calisanService.dukkaninCalisaniniGetir(DUKKAN, AHMET)).thenReturn(ahmet);
        when(calisanService.dukkaninCalisaniniGetir(DUKKAN, MERVE)).thenReturn(merve);
        when(isler.findBySiparisIdAndTur(any(), any())).thenReturn(Optional.empty());
        // Kaydedilen iş bir sonraki aramada bulunur
        when(isler.save(any())).thenAnswer(cagri -> {
            SahaIsi is = cagri.getArgument(0);
            when(isler.findBySiparisIdAndTur(SIPARIS, is.getTur())).thenReturn(Optional.of(is));
            return is;
        });
    }

    @Test
    void ilkAlanGiderBaskasiAlamaz() {
        assertEquals(AHMET, servis.ustlen(DUKKAN, AHMET, SIPARIS, SahaIsiTuru.OLCU).gidenId());
        assertEquals(AHMET, servis.ustlen(DUKKAN, AHMET, SIPARIS, SahaIsiTuru.OLCU).gidenId()); // Çift basma sorun değil
        IsKuraliException hata = assertThrows(IsKuraliException.class,
                () -> servis.ustlen(DUKKAN, MERVE, SIPARIS, SahaIsiTuru.OLCU));
        assertEquals("Bu işe Ahmet Yılmaz gidiyor", hata.getMessage());
        // Patron yine de değiştirebilir
        assertEquals(MERVE, servis.gideniSec(DUKKAN, SIPARIS, SahaIsiTuru.OLCU, MERVE).gidenId());
    }

    @Test
    void isiYalnizGidenVePatronBirakir() {
        Instant yarin = Instant.now().plusSeconds(86400);
        servis.randevuVer(DUKKAN, SIPARIS, SahaIsiTuru.OLCU, yarin);
        servis.ustlen(DUKKAN, AHMET, SIPARIS, SahaIsiTuru.OLCU);
        assertThrows(AccessDeniedException.class, () -> servis.birak(DUKKAN, MERVE, false, SIPARIS, SahaIsiTuru.OLCU));

        SahaIsiResponse cevap = servis.birak(DUKKAN, AHMET, false, SIPARIS, SahaIsiTuru.OLCU);
        assertNull(cevap.gidenId());
        assertEquals(yarin, cevap.randevuZamani()); // Randevu müşteriyle konuşuldu, durur
        servis.ustlen(DUKKAN, MERVE, SIPARIS, SahaIsiTuru.OLCU);
        assertNull(servis.birak(DUKKAN, PATRON, true, SIPARIS, SahaIsiTuru.OLCU).gidenId());
        assertThrows(IsKuraliException.class, () -> servis.birak(DUKKAN, PATRON, true, SIPARIS, SahaIsiTuru.OLCU));
    }

    @Test
    void siparisOIsiBeklemiyorsaYapilamaz() {
        assertThrows(IsKuraliException.class, () -> servis.ustlen(DUKKAN, MERVE, SIPARIS, SahaIsiTuru.MONTAJ));
        for (SiparisDurumKodu durum : SiparisDurumKodu.values()) {
            siparis.setDurum(durum);
            SahaIsiTuru beklenen = durum == SiparisDurumKodu.OLCU_BEKLIYOR ? SahaIsiTuru.OLCU
                    : durum == SiparisDurumKodu.MONTAJ_BEKLIYOR ? SahaIsiTuru.MONTAJ : null;
            assertEquals(beklenen, siparis.sahaIsiTuru(), durum.name());
        }
    }

    @Test
    void yetkisizYaDaGirisiKapaliElemanGidemezPatronGider() {
        siparis.setDurum(SiparisDurumKodu.MONTAJ_BEKLIYOR);
        assertThrows(IsKuraliException.class, () -> servis.ustlen(DUKKAN, AHMET, SIPARIS, SahaIsiTuru.MONTAJ));
        assertThrows(IsKuraliException.class, () -> servis.gideniSec(DUKKAN, SIPARIS, SahaIsiTuru.MONTAJ, AHMET));
        merve.setAktif(false);
        assertThrows(IsKuraliException.class, () -> servis.gideniSec(DUKKAN, SIPARIS, SahaIsiTuru.MONTAJ, MERVE));
        assertEquals(PATRON, servis.gideniSec(DUKKAN, SIPARIS, SahaIsiTuru.MONTAJ, PATRON).gidenId());
    }

    @Test
    void olcuyuBaskasiGirdiyseElemanUstlenemez() {
        siparis.setOlcuyuAlan(ahmet);
        assertThrows(IsKuraliException.class, () -> servis.ustlen(DUKKAN, MERVE, SIPARIS, SahaIsiTuru.OLCU));
        assertEquals(AHMET, servis.ustlen(DUKKAN, AHMET, SIPARIS, SahaIsiTuru.OLCU).gidenId());
    }

    @Test
    void randevuYalnizDegisinceDuyurulur() {
        Instant yarin = Instant.now().plusSeconds(86400);
        Instant ertesiGun = yarin.plusSeconds(86400);
        servis.randevuVer(DUKKAN, SIPARIS, SahaIsiTuru.OLCU, yarin);
        servis.randevuVer(DUKKAN, SIPARIS, SahaIsiTuru.OLCU, yarin); // Aynı zaman yeniden kaydedildi
        servis.randevuVer(DUKKAN, SIPARIS, SahaIsiTuru.OLCU, ertesiGun);
        servis.randevuVer(DUKKAN, SIPARIS, SahaIsiTuru.OLCU, null);

        verify(yayinlayici).publishEvent((Object) new RandevuVerildi(SIPARIS, DUKKAN, SahaIsiTuru.OLCU, yarin, false));
        verify(yayinlayici).publishEvent((Object) new RandevuVerildi(SIPARIS, DUKKAN, SahaIsiTuru.OLCU, ertesiGun, true));
        verifyNoMoreInteractions(yayinlayici);
    }

    @Test
    void isYalnizPatronBaskasiniSecinceDuyurulur() {
        servis.ustlen(DUKKAN, AHMET, SIPARIS, SahaIsiTuru.OLCU); // Kendisi aldı, haber gerekmez
        servis.gideniSec(DUKKAN, SIPARIS, SahaIsiTuru.OLCU, AHMET);
        servis.gideniSec(DUKKAN, SIPARIS, SahaIsiTuru.OLCU, MERVE);

        verify(yayinlayici).publishEvent((Object) new SahaIsiVerildi(SIPARIS, DUKKAN, SahaIsiTuru.OLCU, MERVE, null));
        verifyNoMoreInteractions(yayinlayici);
    }

    @Test
    void gidenBelliyseBaskaElemanOlcuGiremez() {
        SiparisRepository siparisler = mock(SiparisRepository.class);
        SiparisKalemiRepository kalemler = mock(SiparisKalemiRepository.class);
        SiparisServiceImpl siparisServisi = new SiparisServiceImpl(siparisler, kalemler, null, isler, new SiparisMapper(),
                null, null, null, calisanService, null, null, null, List.of());
        when(siparisler.findKilitliByIdAndDukkanId(SIPARIS, DUKKAN)).thenReturn(Optional.of(siparis));
        when(kalemler.findByIdAndSiparisId(1L, SIPARIS)).thenReturn(Optional.of(new KumasliKalem()));
        servis.ustlen(DUKKAN, AHMET, SIPARIS, SahaIsiTuru.OLCU);

        assertThrows(AccessDeniedException.class, () -> siparisServisi.olculeriKaydet(
                DUKKAN, MERVE, false, SIPARIS, 1L, new OlcuKaydetRequest(List.of())));
        assertNull(siparis.getOlcuyuAlan());
    }

}
