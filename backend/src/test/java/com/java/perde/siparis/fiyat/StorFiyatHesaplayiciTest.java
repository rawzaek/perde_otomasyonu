package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.KarBirimi;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.ortak.exception.IsKuraliException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Spring ve veritabanı gerekmez. Beklenen sayılar elle hesaplanmıştır. */
class StorFiyatHesaplayiciTest {

    private final StorFiyatHesaplayici hesaplayici = new StorFiyatHesaplayici();

    private static BigDecimal b(String sayi) {
        return new BigDecimal(sayi);
    }

    private static FiyatGirdisi girdi(StorTuru tur, KarBirimi karBirimi, String karTutari, String boy) {
        OlcuGirdisi olcu = new OlcuGirdisi(b("150"), boy == null ? null : b(boy), null);
        return new FiyatGirdisi(List.of(olcu), b("400"), null, null, karBirimi, b(karTutari), tur);
    }

    @Test
    void normalStor() {
        // 1.5 m x 2 m = 3 m²; alış 400 x 3 x 1 = 1200; kâr 50 x 3 = 150
        FiyatSonucu sonuc = hesaplayici.hesapla(girdi(StorTuru.NORMAL, KarBirimi.METREKARE, "50", "200"));

        assertEquals(b("1200.00"), sonuc.getAlisFiyati());
        assertEquals(b("0.00"), sonuc.getIscilikUcreti());
        assertEquals(b("150.00"), sonuc.getKarTutari());
        assertEquals(b("1350.00"), sonuc.getSatisFiyati());
        assertNull(sonuc.getKumasMetresi()); // Fabrikaya kumaş metresi değil en ve boy söylenir
    }

    @Test
    void zebraAlisiIkiKatiOlurKarAyniKalir() {
        FiyatSonucu normal = hesaplayici.hesapla(girdi(StorTuru.NORMAL, KarBirimi.METREKARE, "50", "200"));
        FiyatSonucu zebra = hesaplayici.hesapla(girdi(StorTuru.ZEBRA, KarBirimi.METREKARE, "50", "200"));

        assertEquals(b("2400.00"), zebra.getAlisFiyati());
        assertEquals(normal.getAlisFiyati().multiply(b("2")), zebra.getAlisFiyati());
        assertEquals(normal.getKarTutari(), zebra.getKarTutari()); // Katsayı kâra uygulanmaz
        assertEquals(b("2550.00"), zebra.getSatisFiyati());
    }

    @Test
    void karMetreBasiOlursaToplamEnleCarpilir() {
        // Toplam en 1.5 m; kâr 20 x 1.5 = 30
        FiyatSonucu sonuc = hesaplayici.hesapla(girdi(StorTuru.NORMAL, KarBirimi.METRE, "20", "200"));

        assertEquals(b("30.00"), sonuc.getKarTutari());
        assertEquals(b("1230.00"), sonuc.getSatisFiyati());
    }

    @Test
    void boyYoksaHataVerir() {
        assertThrows(IsKuraliException.class,
                () -> hesaplayici.hesapla(girdi(StorTuru.NORMAL, KarBirimi.METREKARE, "50", null)));
    }

}
