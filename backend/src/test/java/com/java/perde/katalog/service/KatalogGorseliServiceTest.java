package com.java.perde.katalog.service;

import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.KumasGorseli;
import com.java.perde.katalog.enums.GorselBoyutu;
import com.java.perde.katalog.repository.KumasGorseliRepository;
import com.java.perde.katalog.service.impl.KumasGorseliServiceImpl;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Üç fotoğraf türünün ortak kuralları, kumaş üzerinden denenir. Veritabanı gerekmez: repository ve kumaş servisi sahte (mock) nesnelerdir. */
@ExtendWith(MockitoExtension.class)
class KatalogGorseliServiceTest {

    private static final Long DUKKAN = 1L;
    private static final Long KUMAS = 5L;

    @Mock
    private KumasGorseliRepository kumasGorseliRepository;
    @Mock
    private KumasService kumasService;

    @InjectMocks
    private KumasGorseliServiceImpl servis;

    // Verilen boyda düz bir resim dosyası üretir
    private static byte[] resim(int en, int boy, String tur) throws IOException {
        ByteArrayOutputStream cikti = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(en, boy, BufferedImage.TYPE_INT_RGB), tur, cikti);
        return cikti.toByteArray();
    }

    private KumasGorseli kaydedilen() {
        ArgumentCaptor<KumasGorseli> yakalanan = ArgumentCaptor.forClass(KumasGorseli.class);
        verify(kumasGorseliRepository).save(yakalanan.capture());
        return yakalanan.getValue();
    }

    @Test
    void yeniFotografKaydedilir() throws IOException {
        Kumas kumas = new Kumas();
        when(kumasService.dukkaninKumasiniGetir(DUKKAN, KUMAS)).thenReturn(kumas);
        when(kumasGorseliRepository.kaleminGorseli(KUMAS)).thenReturn(Optional.empty());
        byte[] buyuk = resim(1200, 900, "jpg");
        byte[] kucuk = resim(400, 300, "jpg");

        servis.kaydet(DUKKAN, KUMAS, buyuk, kucuk);

        KumasGorseli gorsel = kaydedilen();
        assertSame(kumas, gorsel.getKalem());
        assertEquals("image/jpeg", gorsel.getIcerikTuru());
        assertArrayEquals(buyuk, gorsel.getBuyuk());
        assertArrayEquals(kucuk, gorsel.getKucuk());
    }

    @Test
    void ikinciFotografAyniKaydinUzerineYazilir() throws IOException {
        KumasGorseli eski = new KumasGorseli();
        when(kumasService.dukkaninKumasiniGetir(DUKKAN, KUMAS)).thenReturn(new Kumas());
        when(kumasGorseliRepository.kaleminGorseli(KUMAS)).thenReturn(Optional.of(eski));

        servis.kaydet(DUKKAN, KUMAS, resim(10, 10, "png"), resim(5, 5, "png"));

        assertSame(eski, kaydedilen());
        assertEquals("image/png", eski.getIcerikTuru());
    }

    @Test
    void resimOlmayanDosyaReddedilir() {
        byte[] metin = "<html>resim degil</html>".getBytes();
        assertThrows(IsKuraliException.class, () -> servis.kaydet(DUKKAN, KUMAS, metin, metin));
        verify(kumasGorseliRepository, never()).save(any());
    }

    @Test
    void bosYarimVeDesteklenmeyenDosyaReddedilir() throws IOException {
        byte[] saglam = resim(40, 40, "png");
        byte[] yarim = Arrays.copyOf(saglam, 30);
        byte[] gif = resim(40, 40, "gif");
        assertThrows(IsKuraliException.class, () -> servis.kaydet(DUKKAN, KUMAS, new byte[0], saglam));
        assertThrows(IsKuraliException.class, () -> servis.kaydet(DUKKAN, KUMAS, yarim, saglam));
        assertThrows(IsKuraliException.class, () -> servis.kaydet(DUKKAN, KUMAS, gif, gif));
        verify(kumasGorseliRepository, never()).save(any());
    }

    @Test
    void sinirdanBuyukFotografReddedilir() throws IOException {
        byte[] kucuk = resim(400, 400, "jpg");
        byte[] cokGenis = resim(1201, 10, "jpg");
        byte[] buyuk = resim(1200, 10, "jpg");
        byte[] cokBuyukKucuk = resim(10, 401, "jpg");
        assertThrows(IsKuraliException.class, () -> servis.kaydet(DUKKAN, KUMAS, cokGenis, kucuk));
        assertThrows(IsKuraliException.class, () -> servis.kaydet(DUKKAN, KUMAS, buyuk, cokBuyukKucuk));
        verify(kumasGorseliRepository, never()).save(any());
    }

    @Test
    void baskaDukkaninKumasinaDokunulamaz() throws IOException {
        when(kumasService.dukkaninKumasiniGetir(DUKKAN, KUMAS)).thenThrow(new KayitBulunamadiException("Kumaş bulunamadı"));
        byte[] foto = resim(10, 10, "jpg");
        assertThrows(KayitBulunamadiException.class, () -> servis.kaydet(DUKKAN, KUMAS, foto, foto));
        assertThrows(KayitBulunamadiException.class, () -> servis.sil(DUKKAN, KUMAS));
        verifyNoInteractions(kumasGorseliRepository);
    }

    @Test
    void olmayanFotografBulunamadiVerir() {
        when(kumasGorseliRepository.kucukGorsel(DUKKAN, KUMAS)).thenReturn(Optional.empty());
        assertThrows(KayitBulunamadiException.class, () -> servis.getir(DUKKAN, KUMAS, GorselBoyutu.KUCUK));
    }

}
