package com.java.perde.uyelik.service;

import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.mapper.ElemanMapper;
import com.java.perde.uyelik.repository.ElemanRepository;
import com.java.perde.uyelik.service.impl.ElemanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Eleman yönetimi kuralları. Veritabanı gerekmez: repository sahte (mock) nesnedir. */
class ElemanServiceTest {

    private static final Long DUKKAN = 5L;
    private static final Long ELEMAN = 7L;

    private final ElemanRepository elemanlar = mock(ElemanRepository.class);
    private final ElemanServiceImpl servis = new ElemanServiceImpl(elemanlar, new ElemanMapper());
    private final Eleman eleman = new Eleman();

    @BeforeEach
    void hazirla() {
        eleman.setDukkan(new Dukkan());
        eleman.setYetkiler(new HashSet<>(Set.of(Yetki.SIPARIS_GORUNTULEME, Yetki.ODEME_ALMA)));
        when(elemanlar.dukkaninElemaniniKilitle(ELEMAN, DUKKAN)).thenReturn(Optional.of(eleman));
    }

    @Test
    void yeniYetkilerEskilerinYerineGecer() {
        ElemanResponse cevap = servis.yetkileriDegistir(DUKKAN, ELEMAN, Set.of(Yetki.SIPARIS_IPTAL));
        assertEquals(Set.of(Yetki.SIPARIS_IPTAL), eleman.getYetkiler());
        assertEquals(Set.of(Yetki.SIPARIS_IPTAL), cevap.yetkiler());

        servis.yetkileriDegistir(DUKKAN, ELEMAN, Set.of()); // Boş liste: hepsi kalkar
        assertTrue(eleman.getYetkiler().isEmpty());
    }

    @Test
    void girisKapanirAcilirYetkilerKalir() {
        assertTrue(eleman.isAktif()); // Yeni eleman girişe açık başlar
        assertFalse(servis.girisIzniniDegistir(DUKKAN, ELEMAN, false).aktif());
        assertFalse(eleman.isAktif());
        assertTrue(servis.girisIzniniDegistir(DUKKAN, ELEMAN, true).aktif());
        assertEquals(Set.of(Yetki.SIPARIS_GORUNTULEME, Yetki.ODEME_ALMA), eleman.getYetkiler());
    }

    @Test
    void baskaDukkaninElemaniBulunamaz() {
        Long baskaDukkan = 6L;
        assertThrows(KayitBulunamadiException.class, () -> servis.yetkileriDegistir(baskaDukkan, ELEMAN, Set.of()));
        assertThrows(KayitBulunamadiException.class, () -> servis.girisIzniniDegistir(baskaDukkan, ELEMAN, false));
        assertTrue(eleman.isAktif());
    }

}
