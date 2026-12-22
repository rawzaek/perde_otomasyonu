package com.java.perde.siparis.fabrika;

import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.katalog.service.KornisModeliService;
import com.java.perde.katalog.service.KumasService;
import com.java.perde.katalog.service.StorJaluziModeliService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.KornisKalemi;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.MekanizmaliKalem;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.fiyat.JaluziFiyatHesaplayici;
import com.java.perde.siparis.fiyat.KornisFiyatHesaplayici;
import com.java.perde.siparis.fiyat.KumasliPerdeFiyatHesaplayici;
import com.java.perde.siparis.fiyat.StorFiyatHesaplayici;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Spring ve veritabanı gerekmez: katalog servisleri sahte (mock). Her fabrikanın doğru takımı verdiği denenir. */
class UrunFabrikasiTest {

    private final KumasService kumasService = mock(KumasService.class);
    private final StorJaluziModeliService modelService = mock(StorJaluziModeliService.class);
    private final KornisModeliService kornisService = mock(KornisModeliService.class);

    private final UrunFabrikasiSecici secici = new UrunFabrikasiSecici(
            new KumasliUrunFabrikasi(kumasService), new StorFabrikasi(modelService),
            new JaluziFabrikasi(modelService), new KornisFabrikasi(kornisService));

    @Test
    void kumasliTakim() {
        Kumas kumas = new Kumas();
        when(kumasService.dukkaninKumasiniGetir(1L, 5L)).thenReturn(kumas);
        UrunFabrikasi fabrika = secici.sec(UrunAilesi.KUMASLI, null);

        assertSame(kumas, fabrika.katalogKalemiGetir(1L, new UrunTuru(), 5L));
        SiparisKalemi kalem = fabrika.kalemOlustur(kumas, null);
        assertInstanceOf(KumasliKalem.class, kalem);
        assertSame(kumas, kalem.katalogKalemi());
        assertInstanceOf(KumasliPerdeFiyatHesaplayici.class, fabrika.hesaplayiciOlustur());
        assertNotSame(kalem, fabrika.kalemOlustur(kumas, null)); // Her oda için ayrı kalem
    }

    @Test
    void kornisTakimi() {
        KornisModeli model = new KornisModeli();
        when(kornisService.dukkaninKornisModeliniGetir(1L, 5L)).thenReturn(model);
        UrunFabrikasi fabrika = secici.sec(UrunAilesi.METRELIK, null);

        assertSame(model, fabrika.katalogKalemiGetir(1L, new UrunTuru(), 5L));
        SiparisKalemi kalem = fabrika.kalemOlustur(model, null);
        assertInstanceOf(KornisKalemi.class, kalem);
        assertSame(model, kalem.katalogKalemi());
        assertInstanceOf(KornisFiyatHesaplayici.class, fabrika.hesaplayiciOlustur());
    }

    @Test
    void storTuruDoluysaStorTakimi() {
        StorJaluziModeli model = new StorJaluziModeli();
        for (StorTuru tur : StorTuru.values()) {
            UrunFabrikasi fabrika = secici.sec(UrunAilesi.MEKANIZMALI, tur);
            MekanizmaliKalem kalem = assertInstanceOf(MekanizmaliKalem.class, fabrika.kalemOlustur(model, tur));
            assertSame(model, kalem.katalogKalemi());
            assertEquals(tur, kalem.getStorTuru());
            assertInstanceOf(StorFiyatHesaplayici.class, fabrika.hesaplayiciOlustur());
        }
    }

    @Test
    void storTuruBossaJaluziTakimi() {
        UrunFabrikasi fabrika = secici.sec(UrunAilesi.MEKANIZMALI, null);
        MekanizmaliKalem kalem = assertInstanceOf(MekanizmaliKalem.class,
                fabrika.kalemOlustur(new StorJaluziModeli(), null));
        assertNull(kalem.getStorTuru());
        assertInstanceOf(JaluziFiyatHesaplayici.class, fabrika.hesaplayiciOlustur());
    }

    @Test
    void modelBaskaUrunTurununseHataVerir() {
        UrunTuru stor = mock(UrunTuru.class); // id'nin setter'ı yok, sahte nesneyle verilir
        UrunTuru jaluzi = mock(UrunTuru.class);
        when(stor.getId()).thenReturn(10L);
        when(jaluzi.getId()).thenReturn(20L);
        StorJaluziModeli model = new StorJaluziModeli();
        model.setUrunTuru(stor);
        when(modelService.dukkaninStorJaluziModeliniGetir(1L, 5L)).thenReturn(model);
        UrunFabrikasi fabrika = secici.sec(UrunAilesi.MEKANIZMALI, null);

        assertSame(model, fabrika.katalogKalemiGetir(1L, stor, 5L));
        assertThrows(IsKuraliException.class, () -> fabrika.katalogKalemiGetir(1L, jaluzi, 5L));
    }

    @Test
    void storTuruBaskaUrundeGirilemez() {
        assertThrows(IsKuraliException.class, () -> secici.sec(UrunAilesi.KUMASLI, StorTuru.NORMAL));
        assertThrows(IsKuraliException.class, () -> secici.sec(UrunAilesi.METRELIK, StorTuru.ZEBRA));
    }

    @Test
    void tadilatSimdilikAlinamaz() {
        assertThrows(IsKuraliException.class, () -> secici.sec(UrunAilesi.TADILAT, null));
    }

}
