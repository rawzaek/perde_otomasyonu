package com.java.perde.siparis.service;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.mapper.SiparisMapper;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.repository.SiparisKalemiRepository;
import com.java.perde.siparis.repository.SiparisRepository;
import com.java.perde.siparis.service.impl.SiparisServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @InjectMocks // Yukarıdaki sahte nesneleri servise verir
    private SiparisServiceImpl servis;

    private Siparis kayitliSiparis(SiparisDurumKodu durum) {
        Siparis siparis = new Siparis();
        siparis.setDurum(durum);
        when(siparisRepository.findByIdAndDukkanId(SIPARIS, DUKKAN)).thenReturn(Optional.of(siparis));
        return siparis;
    }

    @Test
    void durumIlerleyinceOlayYayinlanir() {
        kayitliSiparis(SiparisDurumKodu.TALEP_ALINDI);

        servis.durumIlerlet(DUKKAN, CALISAN, true, Set.of(), SIPARIS);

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
                () -> servis.durumIlerlet(DUKKAN, CALISAN, false, Set.of(), SIPARIS));
        verifyNoInteractions(olayYayinlayici);
    }

    @Test
    void sonDurumdaOlayYayinlanmaz() {
        kayitliSiparis(SiparisDurumKodu.TESLIM_EDILDI);

        assertThrows(IsKuraliException.class,
                () -> servis.durumIlerlet(DUKKAN, CALISAN, true, Set.of(), SIPARIS));
        verifyNoInteractions(olayYayinlayici);
    }

    @Test
    void dukkaninSiparisiGelirBaskaDukkaninkiBulunamaz() {
        Siparis siparis = kayitliSiparis(SiparisDurumKodu.TALEP_ALINDI);
        assertSame(siparis, servis.dukkaninSiparisiniGetir(DUKKAN, SIPARIS));

        Long baskaDukkan = 2L;
        when(siparisRepository.findByIdAndDukkanId(SIPARIS, baskaDukkan)).thenReturn(Optional.empty());
        assertThrows(KayitBulunamadiException.class, () -> servis.dukkaninSiparisiniGetir(baskaDukkan, SIPARIS));
    }

}
