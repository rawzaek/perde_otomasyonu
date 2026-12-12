package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.KarBirimi;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Spring ve veritabanı gerekmez. Beklenen sayılar elle hesaplanmıştır. */
class JaluziFiyatHesaplayiciTest {

    private static BigDecimal b(String sayi) {
        return new BigDecimal(sayi);
    }

    @Test
    void metrekareBasiHesaplanir() {
        // 1 m x 1.5 m = 1.5 m²; alış 300 x 1.5 = 450; kâr 40 x 1.5 = 60
        FiyatGirdisi girdi = new FiyatGirdisi(List.of(new OlcuGirdisi(b("100"), b("150"), null)),
                b("300"), null, null, KarBirimi.METREKARE, b("40"), null);

        FiyatSonucu sonuc = new JaluziFiyatHesaplayici().hesapla(girdi);

        assertEquals(b("450.00"), sonuc.getAlisFiyati());
        assertEquals(b("0.00"), sonuc.getIscilikUcreti());
        assertEquals(b("60.00"), sonuc.getKarTutari());
        assertEquals(b("510.00"), sonuc.getSatisFiyati());
        assertNull(sonuc.getKumasMetresi());
    }

}
