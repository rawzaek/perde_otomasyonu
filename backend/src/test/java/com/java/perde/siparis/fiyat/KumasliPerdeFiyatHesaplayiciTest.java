package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.katalog.enums.KarBirimi;
import com.java.perde.ortak.exception.IsKuraliException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Spring ve veritabanı gerekmez: hesaplayıcı düz bir sınıftır. Beklenen sayılar elle hesaplanmıştır. */
class KumasliPerdeFiyatHesaplayiciTest {

    private final KumasliPerdeFiyatHesaplayici hesaplayici = new KumasliPerdeFiyatHesaplayici();

    private static BigDecimal b(String sayi) {
        return new BigDecimal(sayi);
    }

    private static OlcuGirdisi olcu(String en, String pile) {
        return new OlcuGirdisi(b(en), null, b(pile));
    }

    @Test
    void tekCamMetreBasiDikis() {
        // 300 cm = 3 m; 3 x 2.5 = 7.5 m kumaş. Alış 100 x 7.5 = 750; dikiş 20 x 7.5 = 150; kâr 10 x 7.5 = 75
        FiyatGirdisi girdi = new FiyatGirdisi(List.of(olcu("300", "2.5")),
                b("100"), b("20"), HesapBirimi.METRE, KarBirimi.METRE, b("10"), null);

        FiyatSonucu sonuc = hesaplayici.hesapla(girdi);

        assertEquals(b("7.50"), sonuc.getKumasMetresi());
        assertEquals(b("750.00"), sonuc.getAlisFiyati());
        assertEquals(b("150.00"), sonuc.getIscilikUcreti());
        assertEquals(b("75.00"), sonuc.getKarTutari());
        assertEquals(b("975.00"), sonuc.getSatisFiyati());
    }

    @Test
    void ikiCamToplanir() {
        // 3 x 2.5 = 7.5 ve 1.2 x 2.5 = 3.0; toplam 10.5 m
        FiyatGirdisi girdi = new FiyatGirdisi(List.of(olcu("300", "2.5"), olcu("120", "2.5")),
                b("100"), b("20"), HesapBirimi.METRE, KarBirimi.METRE, b("10"), null);

        FiyatSonucu sonuc = hesaplayici.hesapla(girdi);

        assertEquals(b("10.50"), sonuc.getKumasMetresi());
        assertEquals(b("1050.00"), sonuc.getAlisFiyati());
        assertEquals(b("210.00"), sonuc.getIscilikUcreti());
        assertEquals(b("105.00"), sonuc.getKarTutari());
        assertEquals(b("1365.00"), sonuc.getSatisFiyati());
    }

    @Test
    void dikisMetreDisindaBirimdeHataVerir() {
        // Dikiş sadece metre başı ücretlendirilir
        for (HesapBirimi birim : new HesapBirimi[]{HesapBirimi.PERDE, HesapBirimi.DUGME, HesapBirimi.ADET}) {
            FiyatGirdisi girdi = new FiyatGirdisi(List.of(olcu("300", "2.5")),
                    b("100"), b("20"), birim, KarBirimi.METRE, b("10"), null);

            assertThrows(IsKuraliException.class, () -> hesaplayici.hesapla(girdi));
        }
    }

}
