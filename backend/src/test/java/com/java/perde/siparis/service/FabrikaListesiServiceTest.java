package com.java.perde.siparis.service;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.dto.response.FabrikaListesiResponse;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.MekanizmaliKalem;
import com.java.perde.siparis.entity.Olcu;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.entity.TadilatKalemi;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.mapper.SiparisMapper;
import com.java.perde.siparis.olay.FabrikaIptaliBildirildi;
import com.java.perde.siparis.repository.OlcuRepository;
import com.java.perde.siparis.repository.SiparisKalemiRepository;
import com.java.perde.siparis.repository.SiparisRepository;
import com.java.perde.siparis.service.impl.FabrikaListesiServiceImpl;
import com.java.perde.uyelik.entity.Musteri;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/** Fabrika listesinin gruplaması ve "sipariş verildi" kuralları. Veritabanı gerekmez: repository'ler sahte (mock). */
class FabrikaListesiServiceTest {

    private static final Long DUKKAN = 1L;

    private final SiparisKalemiRepository kalemler = mock(SiparisKalemiRepository.class);
    private final OlcuRepository olculer = mock(OlcuRepository.class);
    private final ApplicationEventPublisher olayYayinlayici = mock(ApplicationEventPublisher.class);
    private final FabrikaListesiServiceImpl servis =
            new FabrikaListesiServiceImpl(mock(SiparisRepository.class), kalemler, olculer, new SiparisMapper(), olayYayinlayici);

    private final Siparis siparis = new Siparis();
    private final Tedarikci cinar = tedarikci(1L, "Çınar Tekstil");
    private final Tedarikci zeren = tedarikci(2L, "Zeren Kumaş");

    private static <T> T idVer(T kayit, Long id) {
        ReflectionTestUtils.setField(kayit, "id", id); // id'yi normalde veritabanı verir
        return kayit;
    }

    private static Tedarikci tedarikci(Long id, String ad) {
        Tedarikci tedarikci = idVer(new Tedarikci(), id);
        tedarikci.setAd(ad);
        return tedarikci;
    }

    private static <T extends KatalogKalemi> T urun(T urun, Long id, String ad, Tedarikci tedarikci) {
        idVer(urun, id);
        urun.setAd(ad);
        urun.setTedarikci(tedarikci);
        return urun;
    }

    private <T extends SiparisKalemi> T kalem(T kalem, Long id, UrunAilesi aile) {
        UrunTuru tur = new UrunTuru();
        tur.setAd("Tül");
        tur.setAile(aile);
        idVer(kalem, id);
        kalem.setSiparis(siparis);
        kalem.setUrunTuru(tur);
        kalem.setOdaAdi("Salon");
        return kalem;
    }

    private KumasliKalem kumasli(Long id, Kumas kumas, String metre) {
        KumasliKalem kalem = kalem(new KumasliKalem(), id, UrunAilesi.KUMASLI);
        kalem.setKumas(kumas);
        kalem.setKumasMetresi(new BigDecimal(metre));
        return kalem;
    }

    private static Olcu olcu(SiparisKalemi kalem) {
        Olcu olcu = new Olcu();
        olcu.setKalem(kalem);
        return olcu;
    }

    @BeforeEach
    void hazirla() {
        Musteri musteri = new Musteri();
        musteri.setAd("Ayşe");
        musteri.setSoyad("Yılmaz");
        siparis.setMusteri(musteri);
        siparis.setDurum(SiparisDurumKodu.HAZIRLANIYOR);
        when(olculer.findByKalemIdInOrderById(any())).thenReturn(List.of());
    }

    @Test
    void tedarikciyeVeUruneGoreToplanir() {
        Kumas keten = urun(new Kumas(), 9L, "Keten", zeren);
        KumasliKalem salon = kumasli(1L, keten, "7.50"), yatak = kumasli(2L, keten, "4.25");
        MekanizmaliKalem stor = kalem(new MekanizmaliKalem(), 3L, UrunAilesi.MEKANIZMALI);
        stor.setModel(urun(new StorJaluziModeli(), 9L, "Zebra stor", zeren)); // Kumaşla aynı numara, ayrı ürün
        KumasliKalem ipek = kumasli(4L, urun(new Kumas(), 5L, "İpek", cinar), "3.00");
        when(kalemler.urunKalemleri(DUKKAN, SiparisDurumKodu.HAZIRLANIYOR)).thenReturn(List.of(salon, yatak, stor, ipek));
        when(olculer.findByKalemIdInOrderById(any())).thenReturn(List.of(olcu(salon), olcu(stor), olcu(stor)));

        List<FabrikaListesiResponse> liste = servis.listele(DUKKAN, false);

        assertEquals(List.of("Çınar Tekstil", "Zeren Kumaş"), // Türkçe sıra: Ç, Z'den önce
                liste.stream().map(FabrikaListesiResponse::tedarikciAd).toList());
        List<FabrikaListesiResponse.Urun> zerenden = liste.get(1).urunler();
        assertEquals(List.of("Keten", "Zebra stor"), zerenden.stream().map(FabrikaListesiResponse.Urun::ad).toList());
        assertEquals(new BigDecimal("11.75"), zerenden.get(0).toplamMetre());
        assertNull(zerenden.get(0).adet());
        assertEquals(2, zerenden.get(1).adet());
        assertNull(zerenden.get(1).toplamMetre());
    }

    @Test
    void verilenlerAyriListelenir() {
        Kumas keten = urun(new Kumas(), 9L, "Keten", zeren);
        KumasliKalem verilmis = kumasli(1L, keten, "7.50"), bekleyen = kumasli(2L, keten, "4.25");
        verilmis.setFabrikaSiparisZamani(Instant.now());
        when(kalemler.urunKalemleri(DUKKAN, SiparisDurumKodu.HAZIRLANIYOR)).thenReturn(List.of(verilmis, bekleyen));

        assertEquals(new BigDecimal("4.25"), servis.listele(DUKKAN, false).get(0).urunler().get(0).toplamMetre());
        assertEquals(new BigDecimal("7.50"), servis.listele(DUKKAN, true).get(0).urunler().get(0).toplamMetre());
    }

    @Test
    void isaretlenirIkinciKezIstenemezGeriAlinir() {
        KumasliKalem kalem = kumasli(1L, urun(new Kumas(), 9L, "Keten", zeren), "7.50");
        when(kalemler.findByIdInAndSiparisDukkanId(Set.of(1L), DUKKAN)).thenReturn(List.of(kalem));

        servis.isaretle(DUKKAN, Set.of(1L), true);
        assertNotNull(kalem.getFabrikaSiparisZamani());
        assertThrows(IsKuraliException.class, () -> servis.isaretle(DUKKAN, Set.of(1L), true));
        servis.isaretle(DUKKAN, Set.of(1L), false);
        assertNull(kalem.getFabrikaSiparisZamani());
    }

    @Test
    void iptalFabrikayaBildirilinceSiparisVeTedarikciBasinaBirKezDuyurulur() {
        idVer(siparis, 42L);
        Kumas keten = urun(new Kumas(), 9L, "Keten", zeren);
        KumasliKalem salon = kumasli(1L, keten, "7.50"), yatak = kumasli(2L, keten, "4.25");
        salon.setFabrikaIptaliBekliyor(true);
        yatak.setFabrikaIptaliBekliyor(true);
        when(kalemler.findByIdInAndSiparisDukkanId(any(), any())).thenReturn(List.of(salon, yatak));

        servis.iptaliBildirildi(DUKKAN, Set.of(1L, 2L));

        assertFalse(salon.isFabrikaIptaliBekliyor());
        assertFalse(yatak.isFabrikaIptaliBekliyor());
        verify(olayYayinlayici).publishEvent(new FabrikaIptaliBildirildi(42L, DUKKAN, "Zeren Kumaş"));
        // İkinci kez bildirilemez, yeni duyuru da çıkmaz
        assertThrows(IsKuraliException.class, () -> servis.iptaliBildirildi(DUKKAN, Set.of(1L, 2L)));
        verifyNoMoreInteractions(olayYayinlayici);
    }

    @Test
    void uygunOlmayanKalemIsaretlenemez() {
        KumasliKalem kalem = kumasli(1L, urun(new Kumas(), 9L, "Keten", zeren), "7.50");
        when(kalemler.findByIdInAndSiparisDukkanId(any(), any())).thenReturn(List.of(kalem));
        assertThrows(KayitBulunamadiException.class, () -> servis.isaretle(DUKKAN, Set.of(1L, 2L), true)); // Biri bulunamadı
        siparis.setDurum(SiparisDurumKodu.MONTAJ_BEKLIYOR);
        assertThrows(IsKuraliException.class, () -> servis.isaretle(DUKKAN, Set.of(1L), true));

        siparis.setDurum(SiparisDurumKodu.HAZIRLANIYOR);
        TadilatKalemi tadilat = kalem(new TadilatKalemi(), 3L, UrunAilesi.TADILAT);
        when(kalemler.findByIdInAndSiparisDukkanId(any(), any())).thenReturn(List.of(tadilat));
        assertThrows(IsKuraliException.class, () -> servis.isaretle(DUKKAN, Set.of(3L), true));
        assertNull(kalem.getFabrikaSiparisZamani());
    }

}
