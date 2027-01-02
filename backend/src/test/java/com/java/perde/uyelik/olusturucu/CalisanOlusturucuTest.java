package com.java.perde.uyelik.olusturucu;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.dto.request.KatilRequest;
import com.java.perde.uyelik.dto.request.TerziKayitRequest;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.DavetKodu;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.enums.DavetTuru;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.mapper.PatronMapper;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.repository.DavetKoduRepository;
import com.java.perde.uyelik.repository.DukkanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Veritabanı gerekmez: repository'ler ve şifreleyici sahte (mock) nesnelerdir. */
@ExtendWith(MockitoExtension.class)
class CalisanOlusturucuTest {

    private static final String EPOSTA = "ayse@ornek.com";
    private static final String SIFRE = "gizli-sifre";

    @Mock
    private CalisanRepository calisanRepository;
    @Mock
    private DukkanRepository dukkanRepository;
    @Mock
    private DavetKoduRepository davetKoduRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private PatronOlusturucu patronOlusturucu;
    private ElemanOlusturucu elemanOlusturucu;
    private TerziOlusturucu terziOlusturucu;

    @BeforeEach
    void hazirla() {
        patronOlusturucu = new PatronOlusturucu(calisanRepository, passwordEncoder, dukkanRepository, new PatronMapper());
        elemanOlusturucu = new ElemanOlusturucu(calisanRepository, passwordEncoder, davetKoduRepository);
        terziOlusturucu = new TerziOlusturucu(calisanRepository, passwordEncoder);
    }

    private static DukkanOlusturRequest patronIstegi() {
        return new DukkanOlusturRequest("Ayşe Perde", "Ayşe", "Yılmaz", "05551112233", EPOSTA, SIFRE);
    }

    private static KatilRequest elemanIstegi(String kod) {
        return new KatilRequest(kod, "Ayşe", "Yılmaz", "05551112233", EPOSTA, SIFRE);
    }

    private static TerziKayitRequest terziIstegi() {
        return new TerziKayitRequest("Ayşe", "Yılmaz", "05551112233", EPOSTA, SIFRE);
    }

    private DavetKodu kayitliKod(DavetTuru tur) {
        DavetKodu davetKodu = new DavetKodu();
        davetKodu.setTur(tur);
        davetKodu.setDukkan(new Dukkan());
        davetKodu.setYetkiler(Set.of(Yetki.values()[0]));
        when(davetKoduRepository.findByKod("ABC123")).thenReturn(Optional.of(davetKodu));
        return davetKodu;
    }

    private void ortakAlanlarDogruVeKaydedildi(Calisan calisan) {
        assertEquals("Ayşe", calisan.getAd());
        assertEquals("Yılmaz", calisan.getSoyad());
        assertEquals("05551112233", calisan.getTelefon());
        assertEquals(EPOSTA, calisan.getEposta());
        assertEquals("hash", calisan.getSifreHash()); // Düz şifre saklanmaz
        verify(calisanRepository).save(calisan);
    }

    @Test
    void patronYeniDukkaniylaOlusturulur() {
        when(passwordEncoder.encode(SIFRE)).thenReturn("hash");
        when(dukkanRepository.save(any(Dukkan.class))).thenAnswer(cagri -> cagri.getArgument(0));

        Patron patron = patronOlusturucu.kaydet(patronIstegi());

        ortakAlanlarDogruVeKaydedildi(patron);
        assertEquals("Ayşe Perde", patron.getDukkan().getAd());
        verify(dukkanRepository).save(patron.getDukkan());
    }

    @Test
    void elemanDukkaniVeYetkileriKoddanAlir() {
        when(passwordEncoder.encode(SIFRE)).thenReturn("hash");
        DavetKodu davetKodu = kayitliKod(DavetTuru.ELEMAN);
        when(davetKoduRepository.kullanildiIsaretle(any(), any())).thenReturn(1);

        Eleman eleman = elemanOlusturucu.kaydet(elemanIstegi(" abc123 ")); // Boşluk ve küçük harf sorun olmaz

        ortakAlanlarDogruVeKaydedildi(eleman);
        assertSame(davetKodu.getDukkan(), eleman.getDukkan());
        assertEquals(davetKodu.getYetkiler(), eleman.getYetkiler());
        assertNotSame(davetKodu.getYetkiler(), eleman.getYetkiler()); // Liste kopyadır
    }

    @Test
    void terziDukkansizOlusturulur() {
        when(passwordEncoder.encode(SIFRE)).thenReturn("hash");

        Terzi terzi = terziOlusturucu.kaydet(terziIstegi());

        ortakAlanlarDogruVeKaydedildi(terzi);
        verifyNoInteractions(dukkanRepository, davetKoduRepository);
    }

    @Test
    void epostaKayitliysaHicbirRolOlusturulmaz() {
        when(calisanRepository.existsByEposta(EPOSTA)).thenReturn(true);

        assertThrows(IsKuraliException.class, () -> patronOlusturucu.kaydet(patronIstegi()));
        assertThrows(IsKuraliException.class, () -> elemanOlusturucu.kaydet(elemanIstegi("ABC123")));
        assertThrows(IsKuraliException.class, () -> terziOlusturucu.kaydet(terziIstegi()));

        verify(calisanRepository, never()).save(any());
        verifyNoInteractions(dukkanRepository, davetKoduRepository); // Dükkan açılmaz, davet kodu harcanmaz
    }

    @Test
    void terziKoduylaElemanOlunmaz() {
        kayitliKod(DavetTuru.TERZI);

        assertThrows(IsKuraliException.class, () -> elemanOlusturucu.kaydet(elemanIstegi("ABC123")));
        verify(davetKoduRepository, never()).kullanildiIsaretle(any(), any());
        verify(calisanRepository, never()).save(any());
    }

    @Test
    void kullanilmisKodlaElemanOlunmaz() {
        kayitliKod(DavetTuru.ELEMAN);
        when(davetKoduRepository.kullanildiIsaretle(any(), any())).thenReturn(0);

        assertThrows(IsKuraliException.class, () -> elemanOlusturucu.kaydet(elemanIstegi("ABC123")));
        verify(calisanRepository, never()).save(any());
    }

}
