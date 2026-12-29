package com.java.perde.siparis.service;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.dto.request.DurumIlerletRequest;
import com.java.perde.siparis.dto.request.SiparisIptalRequest;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.mapper.SiparisMapper;
import com.java.perde.siparis.olay.FabrikaIptaliBekliyor;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.repository.SiparisKalemiRepository;
import com.java.perde.siparis.repository.SiparisRepository;
import com.java.perde.siparis.service.impl.SiparisServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Veritabanı gerekmez: repository ve olay yayınlayıcı sahte (mock) nesnelerdir. */
@ExtendWith(MockitoExtension.class)
class SiparisDurumOlayiTest {

    private static final Long DUKKAN = 1L;
    private static final Long CALISAN = 7L;
    private static final Long SIPARIS = 42L;

    @Mock
    private SiparisRepository siparisRepository;
    @Mock
    private SiparisKalemiRepository siparisKalemiRepository;
    @Mock
    private SiparisMapper siparisMapper;
    @Mock
    private ApplicationEventPublisher olayYayinlayici;

    @Spy // Kontrol eklenmezse sipariş serbestçe ilerler
    private List<IlerletmeKontrolu> kontroller = new ArrayList<>();

    @InjectMocks // Yukarıdaki sahte nesneleri servise verir
    private SiparisServiceImpl servis;

    private Siparis kayitliSiparis(SiparisDurumKodu durum) {
        Siparis siparis = new Siparis();
        siparis.setDurum(durum);
        when(siparisRepository.findKilitliByIdAndDukkanId(SIPARIS, DUKKAN)).thenReturn(Optional.of(siparis));
        return siparis;
    }

    private static DurumIlerletRequest istek(SiparisDurumKodu beklenen) {
        return new DurumIlerletRequest(beklenen, null);
    }

    @Test
    void ekranEskiyseIlerletilmez() {
        Siparis siparis = kayitliSiparis(SiparisDurumKodu.ONAY_BEKLIYOR); // Başkası bu arada ilerletmiş

        assertThrows(IsKuraliException.class, () -> servis.durumIlerlet(
                DUKKAN, CALISAN, true, Set.of(), SIPARIS, istek(SiparisDurumKodu.OLCU_BEKLIYOR)));
        assertEquals(SiparisDurumKodu.ONAY_BEKLIYOR, siparis.getDurum());
        verifyNoInteractions(olayYayinlayici);
    }

    @Test
    void iptaldeGerekceYazilirVeOlayYayinlanir() {
        Siparis siparis = kayitliSiparis(SiparisDurumKodu.HAZIRLANIYOR);

        servis.iptalEt(DUKKAN, CALISAN, SIPARIS, new SiparisIptalRequest("  Müşteri vazgeçti "));

        assertEquals("Müşteri vazgeçti", siparis.getIptalGerekcesi());
        ArgumentCaptor<SiparisDurumuDegisti> yakalanan = ArgumentCaptor.forClass(SiparisDurumuDegisti.class);
        verify(olayYayinlayici).publishEvent(yakalanan.capture());
        assertEquals(SiparisDurumKodu.HAZIRLANIYOR, yakalanan.getValue().eskiDurum());
        assertEquals(SiparisDurumKodu.IPTAL_EDILDI, yakalanan.getValue().yeniDurum());
    }

    @Test
    void hazirlanirkenIptaldeSadeceFabrikayaVerilenUrunBildirilecekOlur() {
        kayitliSiparis(SiparisDurumKodu.HAZIRLANIYOR);
        KumasliKalem verilmis = new KumasliKalem(), verilmemis = new KumasliKalem();
        verilmis.setFabrikaSiparisZamani(Instant.now());
        when(siparisKalemiRepository.findBySiparisIdOrderById(SIPARIS)).thenReturn(List.of(verilmis, verilmemis));

        servis.iptalEt(DUKKAN, CALISAN, SIPARIS, new SiparisIptalRequest("Vazgeçti"));

        assertTrue(verilmis.isFabrikaIptaliBekliyor());
        assertFalse(verilmemis.isFabrikaIptaliBekliyor());
        verify(olayYayinlayici).publishEvent(new FabrikaIptaliBekliyor(SIPARIS, DUKKAN));
    }

    @Test
    void urunFabrikadanGeldiktenSonrakiIptalFabrikayaBildirilmez() {
        kayitliSiparis(SiparisDurumKodu.MONTAJ_BEKLIYOR);

        servis.iptalEt(DUKKAN, CALISAN, SIPARIS, new SiparisIptalRequest("Vazgeçti"));

        verify(olayYayinlayici, never()).publishEvent(any(FabrikaIptaliBekliyor.class));
    }

    @Test
    void engelVarsaIlerletilmez() {
        Siparis siparis = kayitliSiparis(SiparisDurumKodu.ONAY_BEKLIYOR);
        kontroller.add(id -> Optional.of("Dikiş bitmedi"));

        IsKuraliException hata = assertThrows(IsKuraliException.class, () -> servis.durumIlerlet(
                DUKKAN, CALISAN, true, Set.of(), SIPARIS, istek(SiparisDurumKodu.ONAY_BEKLIYOR)));
        assertEquals("Dikiş bitmedi", hata.getMessage());
        assertEquals(SiparisDurumKodu.ONAY_BEKLIYOR, siparis.getDurum());
    }

    @Test
    void durumIlerleyinceOlayYayinlanir() {
        kayitliSiparis(SiparisDurumKodu.TALEP_ALINDI);

        servis.durumIlerlet(DUKKAN, CALISAN, true, Set.of(), SIPARIS, istek(SiparisDurumKodu.TALEP_ALINDI));

        ArgumentCaptor<SiparisDurumuDegisti> yakalanan = ArgumentCaptor.forClass(SiparisDurumuDegisti.class);
        verify(olayYayinlayici).publishEvent(yakalanan.capture()); // Tam bir kez yayınlanmış olmalı
        SiparisDurumuDegisti olay = yakalanan.getValue();
        assertEquals(SIPARIS, olay.siparisId());
        assertEquals(DUKKAN, olay.dukkanId());
        assertEquals(SiparisDurumKodu.TALEP_ALINDI, olay.eskiDurum());
        assertEquals(SiparisDurumKodu.OLCU_BEKLIYOR, olay.yeniDurum());
        assertEquals(CALISAN, olay.degistirenCalisanId());
        assertNotNull(olay.zaman());
    }

    @Test
    void yetkisizElemandaOlayYayinlanmaz() {
        kayitliSiparis(SiparisDurumKodu.TALEP_ALINDI);

        assertThrows(AccessDeniedException.class,
                () -> servis.durumIlerlet(DUKKAN, CALISAN, false, Set.of(), SIPARIS, istek(SiparisDurumKodu.TALEP_ALINDI)));
        verifyNoInteractions(olayYayinlayici);
    }

    @Test
    void sonDurumdaOlayYayinlanmaz() {
        kayitliSiparis(SiparisDurumKodu.TESLIM_EDILDI);

        assertThrows(IsKuraliException.class,
                () -> servis.durumIlerlet(DUKKAN, CALISAN, true, Set.of(), SIPARIS, istek(SiparisDurumKodu.TESLIM_EDILDI)));
        verifyNoInteractions(olayYayinlayici);
    }

    @Test
    void dukkaninSiparisiGelirBaskaDukkaninkiBulunamaz() {
        Siparis siparis = new Siparis();
        when(siparisRepository.findByIdAndDukkanId(SIPARIS, DUKKAN)).thenReturn(Optional.of(siparis));
        assertSame(siparis, servis.dukkaninSiparisiniGetir(DUKKAN, SIPARIS));

        Long baskaDukkan = 2L;
        when(siparisRepository.findByIdAndDukkanId(SIPARIS, baskaDukkan)).thenReturn(Optional.empty());
        assertThrows(KayitBulunamadiException.class, () -> servis.dukkaninSiparisiniGetir(baskaDukkan, SIPARIS));
    }

}
