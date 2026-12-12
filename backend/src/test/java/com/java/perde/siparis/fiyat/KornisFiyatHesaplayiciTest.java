package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.KarBirimi;
import com.java.perde.ortak.exception.IsKuraliException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Spring ve veritabanı gerekmez. Beklenen sayılar elle hesaplanmıştır. */
class KornisFiyatHesaplayiciTest {

    private static BigDecimal b(String sayi) {
        return new BigDecimal(sayi);
    }

    @Test
    void metreBasiHesaplanir() {
        // 200 cm + 150 cm = 3.5 m; alış 80 x 3.5 = 280; kâr 15 x 3.5 = 52.50
        FiyatGirdisi girdi = new FiyatGirdisi(
                List.of(new OlcuGirdisi(b("200"), null, null), new OlcuGirdisi(b("150"), null, null)),
                b("80"), null, null, KarBirimi.METRE, b("15"), null);

        FiyatSonucu sonuc = new KornisFiyatHesaplayici().hesapla(girdi);

        assertEquals(b("280.00"), sonuc.getAlisFiyati());
        assertEquals(b("52.50"), sonuc.getKarTutari());
        assertEquals(b("332.50"), sonuc.getSatisFiyati());
    }

    @Test
    void olcuYoksaHataVerir() {
        FiyatGirdisi girdi = new FiyatGirdisi(List.of(), b("80"), null, null, KarBirimi.METRE, b("15"), null);

        assertThrows(IsKuraliException.class, () -> new KornisFiyatHesaplayici().hesapla(girdi));
    }

}
