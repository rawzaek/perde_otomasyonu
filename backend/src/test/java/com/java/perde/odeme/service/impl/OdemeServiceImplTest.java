package com.java.perde.odeme.service.impl;

import com.java.perde.odeme.dto.request.OdemeAlRequest;
import com.java.perde.odeme.dto.response.OdemeOzetiResponse;
import com.java.perde.odeme.entity.Odeme;
import com.java.perde.odeme.enums.OdemeDurumu;
import com.java.perde.odeme.enums.OdemeTuru;
import com.java.perde.odeme.enums.OdemeYontemi;
import com.java.perde.odeme.mapper.OdemeMapper;
import com.java.perde.odeme.olay.IbanReddedildi;
import com.java.perde.odeme.olay.IbanTeyitBekliyor;
import com.java.perde.odeme.olay.OdemeAlindi;
import com.java.perde.odeme.repository.OdemeRepository;
import com.java.perde.odeme.repository.TaksitPlaniRepository;
import com.java.perde.odeme.repository.TaksitRepository;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.service.CalisanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Ödeme kuralları. Veritabanı gerekmez: repository'lerin yerine sahte (mock) nesneler kullanılır. */
class OdemeServiceImplTest {

    private final OdemeRepository odemeRepository = mock(OdemeRepository.class);
    private final TaksitPlaniRepository taksitPlaniRepository = mock(TaksitPlaniRepository.class);
    private final ApplicationEventPublisher olayYayinlayici = mock(ApplicationEventPublisher.class);
    private final OdemeServiceImpl servis = new OdemeServiceImpl(odemeRepository, taksitPlaniRepository,
            mock(TaksitRepository.class), new OdemeMapper(), olayYayinlayici,
            mock(SiparisService.class), mock(CalisanService.class));

    // 1000 TL'lik sipariş: 300 TL ödenmiş, 200 TL IBAN teyidi bekliyor
    @BeforeEach
    void hazirla() {
        Siparis siparis = new Siparis();
        siparis.setDukkan(new Dukkan());
        siparis.setTahminiUcret(new BigDecimal("1000.00"));
        when(odemeRepository.siparisiKilitle(5L, 1L)).thenReturn(Optional.of(siparis));
        when(odemeRepository.toplam(any(), any())).thenReturn(new BigDecimal("300.00"));
        when(odemeRepository.toplam(5L, OdemeDurumu.TEYIT_BEKLIYOR)).thenReturn(new BigDecimal("200.00"));
        when(taksitPlaniRepository.findBySiparisId(any())).thenReturn(Optional.empty());
        when(odemeRepository.findBySiparisIdOrderById(any())).thenReturn(List.of());
    }

    @Test
    void teyitBekleyenTutarDaDusulurKalandanFazlasiAlinmaz() {
        assertThrows(IsKuraliException.class, () -> odemeAl("500.01", OdemeYontemi.NAKIT, OdemeTuru.ODEME, false));
        verify(odemeRepository, never()).save(any());
        odemeAl("500.00", OdemeYontemi.NAKIT, OdemeTuru.ODEME, false);
        verify(odemeRepository).save(any(Odeme.class));
    }

    @Test
    void nakitOdemeHemenAlindiOlayiYayinlar() {
        odemeAl("100", OdemeYontemi.NAKIT, OdemeTuru.KAPORA, false);
        verify(olayYayinlayici).publishEvent(isA(OdemeAlindi.class));
    }

    @Test
    void ibanOdemesiTeyitBekler() {
        odemeAl("100", OdemeYontemi.IBAN, OdemeTuru.KAPORA, false);
        verify(olayYayinlayici).publishEvent(isA(IbanTeyitBekliyor.class));
        verify(olayYayinlayici, never()).publishEvent(isA(OdemeAlindi.class));
    }

    @Test
    void reddedilenIbanOlayYayinlar() {
        Odeme odeme = new Odeme();
        odeme.setSiparis(new Siparis());
        odeme.setAlanCalisan(new Patron());
        odeme.setTutar(new BigDecimal("200.00"));
        odeme.setDurum(OdemeDurumu.TEYIT_BEKLIYOR);
        when(odemeRepository.siparisIdBul(7L, 1L)).thenReturn(Optional.of(5L));
        when(odemeRepository.findById(7L)).thenReturn(Optional.of(odeme));

        servis.teyitEt(1L, 7L, false);

        assertEquals(OdemeDurumu.REDDEDILDI, odeme.getDurum());
        verify(olayYayinlayici).publishEvent(isA(IbanReddedildi.class));
        verify(olayYayinlayici, never()).publishEvent(isA(OdemeAlindi.class));
    }

    @Test
    void olcuyeGidenSadeceKaporaAlabilir() {
        assertThrows(AccessDeniedException.class, () -> odemeAl("100", OdemeYontemi.NAKIT, OdemeTuru.ODEME, true));
        OdemeOzetiResponse ozet = odemeAl("100", OdemeYontemi.NAKIT, OdemeTuru.KAPORA, true);
        assertEquals(new BigDecimal("1000.00"), ozet.siparisTutari());
    }

    private OdemeOzetiResponse odemeAl(String tutar, OdemeYontemi yontem, OdemeTuru tur, boolean sadeceKapora) {
        return servis.odemeAl(1L, 2L, sadeceKapora, 5L, new OdemeAlRequest(new BigDecimal(tutar), yontem, tur, null));
    }

}
