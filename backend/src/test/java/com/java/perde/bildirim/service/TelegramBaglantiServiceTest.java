package com.java.perde.bildirim.service;

import com.java.perde.bildirim.dto.response.TelegramBaglantisiResponse;
import com.java.perde.bildirim.entity.TelegramBaglantiKodu;
import com.java.perde.bildirim.mesaj.TelegramBotu;
import com.java.perde.bildirim.repository.TelegramBaglantiKoduRepository;
import com.java.perde.bildirim.service.impl.TelegramBaglantiServiceImpl;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.service.MusteriService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Telegram bağlantı kodunun üretilmesi ve kullanılması. Veritabanı ve Telegram gerekmez. */
class TelegramBaglantiServiceTest {

    private final TelegramBaglantiKoduRepository kodRepository = mock(TelegramBaglantiKoduRepository.class);
    private final MusteriService musteriService = mock(MusteriService.class);
    private final TelegramBotu bot = mock(TelegramBotu.class);
    private final TelegramBaglantiService servis = new TelegramBaglantiServiceImpl(kodRepository, musteriService, bot);

    private final Musteri musteri = new Musteri();

    @BeforeEach
    void hazirla() {
        Dukkan dukkan = new Dukkan();
        dukkan.setAd("Örnek Perde");
        musteri.setDukkan(dukkan);
        when(musteriService.dukkaninMusterisiniGetir(5L, 7L)).thenReturn(musteri);
    }

    @Test
    void baglantiBotunAdresiniVeKoduTasirEskisiSilinir() {
        when(bot.kullaniciAdi()).thenReturn("ornek_perde_bot");

        TelegramBaglantisiResponse cevap = servis.olustur(5L, 7L);

        ArgumentCaptor<TelegramBaglantiKodu> kaydedilen = ArgumentCaptor.forClass(TelegramBaglantiKodu.class);
        InOrder sira = inOrder(kodRepository);
        sira.verify(kodRepository).deleteByMusteriId(7L);
        sira.verify(kodRepository).save(kaydedilen.capture());
        String kod = kaydedilen.getValue().getKod();
        assertTrue(kod.matches("[A-Za-z0-9_-]{32}")); // Telegram'ın kabul ettiği harfler
        assertEquals("https://t.me/ornek_perde_bot?start=" + kod, cevap.adres());
    }

    @Test
    void botYoksaKodUretilmez() {
        when(bot.kullaniciAdi()).thenThrow(new IsKuraliException("Telegram botu henüz açılmadı"));

        assertThrows(IsKuraliException.class, () -> servis.olustur(5L, 7L));

        verify(kodRepository, never()).save(any());
    }

    @Test
    void gecerliKodMusteriyiBaglarVeSilinir() {
        TelegramBaglantiKodu kod = kod(Instant.now().plus(Duration.ofHours(1)));

        assertEquals(Optional.of("Örnek Perde"), servis.kodlaBagla("KOD", 777L));

        assertEquals(777L, musteri.getTelegramSohbetId());
        verify(kodRepository).delete(kod);
    }

    @Test
    void suresiDolanYaDaOlmayanKodBaglamaz() {
        kod(Instant.now().minusSeconds(1));

        assertTrue(servis.kodlaBagla("KOD", 777L).isEmpty());
        assertTrue(servis.kodlaBagla("YOK", 777L).isEmpty());

        assertNull(musteri.getTelegramSohbetId());
    }

    @Test
    void kaldirincaSohbetVeBekleyenKodSilinir() {
        musteri.setTelegramSohbetId(777L);

        servis.kaldir(5L, 7L);

        assertNull(musteri.getTelegramSohbetId());
        verify(kodRepository).deleteByMusteriId(7L);
    }

    private TelegramBaglantiKodu kod(Instant bitis) {
        TelegramBaglantiKodu kod = new TelegramBaglantiKodu();
        kod.setKod("KOD");
        kod.setMusteri(musteri);
        kod.setGecerlilikBitisi(bitis);
        when(kodRepository.findByKod("KOD")).thenReturn(Optional.of(kod));
        return kod;
    }

}
