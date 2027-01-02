package com.java.perde.uretim.service;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uretim.entity.DikisTalebi;
import com.java.perde.uretim.enums.DikisTalebiDurumKodu;
import com.java.perde.uretim.mapper.DikisTalebiMapper;
import com.java.perde.uretim.olay.DikisTalebiGeriCekildi;
import com.java.perde.uretim.olay.DikisTalebiTamamlandi;
import com.java.perde.uretim.repository.DikisTalebiRepository;
import com.java.perde.uretim.repository.TerziFiyatListesiRepository;
import com.java.perde.uretim.service.impl.DikisTalebiServiceImpl;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.service.TerziDukkanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Dikiş bitince ve talep geri çekilince olay yayınlanır. Veritabanı gerekmez. */
class DikisTalebiOlayiTest {

    private static final Long TERZI = 4L;
    private static final Long DUKKAN = 5L;
    private static final Long TALEP = 9L;
    private static final Long SIPARIS = 42L;

    private final DikisTalebiRepository talepler = mock(DikisTalebiRepository.class);
    private final ApplicationEventPublisher olayYayinlayici = mock(ApplicationEventPublisher.class);
    private final DikisTalebiServiceImpl servis = new DikisTalebiServiceImpl(talepler,
            mock(TerziFiyatListesiRepository.class), mock(DikisTalebiMapper.class), olayYayinlayici,
            mock(SiparisService.class), mock(TerziDukkanService.class));

    private final DikisTalebi talep = new DikisTalebi();
    private final Terzi terzi = new Terzi();

    @BeforeEach
    void hazirla() {
        Dukkan dukkan = new Dukkan();
        Siparis siparis = new Siparis();
        ReflectionTestUtils.setField(dukkan, "id", DUKKAN);
        ReflectionTestUtils.setField(siparis, "id", SIPARIS);
        ReflectionTestUtils.setField(terzi, "id", TERZI);
        ReflectionTestUtils.setField(talep, "id", TALEP);
        siparis.setDukkan(dukkan);
        talep.setSiparis(siparis);
        talep.setTerziler(Set.of(terzi));
        when(talepler.terziyeGonderilen(TALEP, TERZI)).thenReturn(Optional.of(talep));
        when(talepler.gecerliTalep(SIPARIS)).thenReturn(Optional.of(talep));
    }

    @Test
    void dikisBitinceOlayYayinlanir() {
        talep.setDurum(DikisTalebiDurumKodu.KABUL_EDILDI);
        talep.setKabulEden(terzi);

        servis.tamamla(TERZI, TALEP);

        verify(olayYayinlayici).publishEvent(new DikisTalebiTamamlandi(TALEP, SIPARIS, DUKKAN, TERZI));
    }

    @Test
    void geriCekilinceOlayYayinlanir() {
        servis.geriCek(DUKKAN, SIPARIS);

        verify(olayYayinlayici).publishEvent(
                new DikisTalebiGeriCekildi(TALEP, SIPARIS, DUKKAN, List.of(TERZI), false));
    }

    @Test
    void terziIsiAldiysaGeriCekilmezOlayYayinlanmaz() {
        talep.setDurum(DikisTalebiDurumKodu.KABUL_EDILDI);

        assertThrows(IsKuraliException.class, () -> servis.geriCek(DUKKAN, SIPARIS));
        verifyNoInteractions(olayYayinlayici);
    }

}
