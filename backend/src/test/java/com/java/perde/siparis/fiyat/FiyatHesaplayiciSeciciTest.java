package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.ortak.exception.IsKuraliException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Spring gerekmez: ürün ailesine ve stor türüne göre doğru hesaplayıcının seçildiği denenir. */
class FiyatHesaplayiciSeciciTest {

    private final FiyatHesaplayiciSecici secici = new FiyatHesaplayiciSecici();

    @Test
    void aileyeGoreSecer() {
        assertInstanceOf(KumasliPerdeFiyatHesaplayici.class, secici.sec(UrunAilesi.KUMASLI, null));
        assertInstanceOf(KornisFiyatHesaplayici.class, secici.sec(UrunAilesi.METRELIK, null));
    }

    @Test
    void storTuruDoluysaStorBossaJaluzi() {
        assertInstanceOf(StorFiyatHesaplayici.class, secici.sec(UrunAilesi.MEKANIZMALI, StorTuru.NORMAL));
        assertInstanceOf(StorFiyatHesaplayici.class, secici.sec(UrunAilesi.MEKANIZMALI, StorTuru.ZEBRA));
        assertInstanceOf(JaluziFiyatHesaplayici.class, secici.sec(UrunAilesi.MEKANIZMALI, null));
    }

    @Test
    void tadilatSimdilikAlinamaz() {
        assertThrows(IsKuraliException.class, () -> secici.sec(UrunAilesi.TADILAT, null));
    }

}
