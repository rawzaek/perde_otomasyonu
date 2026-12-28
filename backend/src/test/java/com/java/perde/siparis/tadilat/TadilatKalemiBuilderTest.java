package com.java.perde.siparis.tadilat;

import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.entity.TadilatKalemi;
import com.java.perde.siparis.enums.TadilatIslemTuru;
import com.java.perde.siparis.enums.TadilatPerdeTuru;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.java.perde.siparis.enums.TadilatIslemTuru.AKSAM_DEGISIMI;
import static com.java.perde.siparis.enums.TadilatIslemTuru.BOY_KISALTMA;
import static com.java.perde.siparis.enums.TadilatIslemTuru.EKSIK_DUGME;
import static com.java.perde.siparis.enums.TadilatIslemTuru.EN_KISALTMA;
import static com.java.perde.siparis.enums.TadilatIslemTuru.IP_DEGISIMI;
import static com.java.perde.siparis.enums.TadilatIslemTuru.TARLATAN_DEGISIMI;
import static com.java.perde.siparis.enums.TadilatPerdeTuru.JALUZI;
import static com.java.perde.siparis.enums.TadilatPerdeTuru.KUMAS;
import static com.java.perde.siparis.enums.TadilatPerdeTuru.STOR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tadilat kaleminin adım adım kurulması (Builder) ve kuralları. Spring ve veritabanı gerekmez. */
class TadilatKalemiBuilderTest {

    private static final BigDecimal OLCU = new BigDecimal("240");

    private static TadilatKalemiBuilder kurucu(TadilatPerdeTuru perde) {
        return new TadilatKalemiBuilder(perde).siparis(new Siparis(), new UrunTuru()).oda(" Salon ");
    }

    // Kısaltmada ölçü verilir, diğerlerinde verilmez
    private static TadilatKalemiBuilder ekle(TadilatKalemiBuilder kurucu, TadilatIslemTuru tur) {
        return kurucu.islem(tur, 1, tur.isOlcuGerekir() ? OLCU : null);
    }

    @Test
    void islemlerAdimAdimEklenirFiyatToplanir() {
        TadilatKalemi kalem = kurucu(KUMAS).aciklama("  ")
                .islem(BOY_KISALTMA, 2, OLCU)
                .islem(EKSIK_DUGME, 5, null)
                .olustur(tur -> new BigDecimal(tur == BOY_KISALTMA ? "150" : "7.50"));

        assertEquals("Salon", kalem.getOdaAdi());
        assertEquals(null, kalem.getAciklama());
        assertEquals(2, kalem.getIslemler().size());
        assertSame(kalem, kalem.getIslemler().get(0).getKalem());
        assertEquals(new BigDecimal("37.50"), kalem.getIslemler().get(1).getTutar());
        assertEquals(new BigDecimal("337.50"), kalem.getSatisFiyati());
        assertEquals(BigDecimal.ZERO, kalem.getKarTutari());
    }

    @Test
    void perdeTurundeOlmayanIslemEklenemez() {
        assertThrows(IsKuraliException.class, () -> ekle(kurucu(STOR), BOY_KISALTMA));
        assertThrows(IsKuraliException.class, () -> ekle(kurucu(JALUZI), EN_KISALTMA));
        assertThrows(IsKuraliException.class, () -> ekle(kurucu(KUMAS), IP_DEGISIMI));
        ekle(ekle(kurucu(STOR), EN_KISALTMA), AKSAM_DEGISIMI);
        ekle(ekle(ekle(kurucu(JALUZI), BOY_KISALTMA), AKSAM_DEGISIMI), IP_DEGISIMI);
    }

    @Test
    void dugmeVeTarlatanBirlikteSecilemez() {
        assertThrows(IsKuraliException.class, () -> ekle(ekle(kurucu(KUMAS), EKSIK_DUGME), TARLATAN_DEGISIMI));
        assertThrows(IsKuraliException.class, () -> ekle(ekle(kurucu(KUMAS), TARLATAN_DEGISIMI), EKSIK_DUGME));
    }

    @Test
    void ayniIslemEksikOlcuVeSifirAdetReddedilir() {
        assertThrows(IsKuraliException.class, () -> ekle(ekle(kurucu(KUMAS), EKSIK_DUGME), EKSIK_DUGME));
        assertThrows(IsKuraliException.class, () -> kurucu(KUMAS).islem(BOY_KISALTMA, 1, null));
        assertThrows(IsKuraliException.class, () -> kurucu(KUMAS).islem(EKSIK_DUGME, 1, OLCU));
        assertThrows(IsKuraliException.class, () -> kurucu(KUMAS).islem(EKSIK_DUGME, 0, null));
    }

    @Test
    void yarimKalemOlusturulamaz() {
        assertThrows(IsKuraliException.class, () -> kurucu(KUMAS).olustur(tur -> BigDecimal.ONE)); // İşlem yok
        assertThrows(IsKuraliException.class,
                () -> ekle(kurucu(KUMAS).oda(" "), EKSIK_DUGME).olustur(tur -> BigDecimal.ONE)); // Oda yok
        assertThrows(IllegalStateException.class,
                () -> ekle(new TadilatKalemiBuilder(KUMAS).oda("Salon"), EKSIK_DUGME).olustur(tur -> BigDecimal.ONE));
    }

}
