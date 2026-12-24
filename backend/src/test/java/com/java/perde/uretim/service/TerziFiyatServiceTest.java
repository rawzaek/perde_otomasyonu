package com.java.perde.uretim.service;

import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uretim.dto.request.TerziFiyatKalemiRequest;
import com.java.perde.uretim.mapper.TerziFiyatMapper;
import com.java.perde.uretim.entity.TerziFiyatListesi;
import com.java.perde.uretim.repository.TerziFiyatKalemiRepository;
import com.java.perde.uretim.repository.TerziFiyatListesiRepository;
import com.java.perde.uretim.service.impl.TerziFiyatServiceImpl;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.service.TerziDukkanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Terzi fiyatı kuralları. Veritabanı gerekmez: repository'ler sahte (mock) nesnelerdir. */
class TerziFiyatServiceTest {

    private static final Long TERZI = 1L;
    private static final Long DUKKAN = 5L;

    private final TerziFiyatListesiRepository listeler = mock(TerziFiyatListesiRepository.class);
    private final TerziFiyatKalemiRepository kalemler = mock(TerziFiyatKalemiRepository.class);
    private final TerziDukkanService terziDukkanService = mock(TerziDukkanService.class);
    private final TerziFiyatServiceImpl servis =
            new TerziFiyatServiceImpl(listeler, kalemler, new TerziFiyatMapper(), terziDukkanService);

    private final TerziFiyatKalemiRequest dikis =
            new TerziFiyatKalemiRequest(" Dikiş ", new BigDecimal("25"), HesapBirimi.METRE);

    @BeforeEach
    void hazirla() {
        when(listeler.terziyiKilitle(TERZI)).thenReturn(Optional.of(new Terzi()));
    }

    @Test
    void bagliOlmadigiDukkanaFiyatGiremez() {
        when(terziDukkanService.terzininDukkaniniGetir(TERZI, DUKKAN)).thenThrow(new KayitBulunamadiException("Dükkan bulunamadı"));
        assertThrows(KayitBulunamadiException.class, () -> servis.kalemEkle(TERZI, DUKKAN, dikis));
        assertThrows(KayitBulunamadiException.class, () -> servis.anaListedenKopyala(TERZI, DUKKAN));
        verify(listeler, never()).save(any());
        verify(kalemler, never()).save(any());
    }

    @Test
    void ayniAdIkinciKezEklenemez() {
        when(listeler.findByTerziIdAndDukkanIsNull(TERZI)).thenReturn(Optional.of(new TerziFiyatListesi()));
        when(kalemler.existsByListeIdAndAd(any(), eq("Dikiş"))).thenReturn(true);
        assertThrows(IsKuraliException.class, () -> servis.kalemEkle(TERZI, null, dikis));
        verify(kalemler, never()).save(any());
    }

    @Test
    void anaListeYoksaBaglanmaYineCalisir() {
        when(listeler.findByTerziIdAndDukkanIsNull(TERZI)).thenReturn(Optional.empty());
        servis.yeniDukkanaKopyala(TERZI, DUKKAN);
        verify(listeler, never()).save(any());
        assertThrows(IsKuraliException.class, () -> servis.anaListedenKopyala(TERZI, DUKKAN)); // Düğmeyle istenirse söylenir
    }

}
