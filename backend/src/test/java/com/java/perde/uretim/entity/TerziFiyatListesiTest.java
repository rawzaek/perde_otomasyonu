package com.java.perde.uretim.entity;

import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Terzi;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Prototype: kopya asıl listeyle aynı içerikte ama ondan bağımsız olmalı. Veritabanı gerekmez. */
class TerziFiyatListesiTest {

    private static TerziFiyatListesi liste(TerziFiyatKalemi... kalemler) {
        TerziFiyatListesi liste = new TerziFiyatListesi();
        liste.setTerzi(new Terzi());
        for (TerziFiyatKalemi kalem : kalemler) {
            kalem.setListe(liste);
            liste.getKalemler().add(kalem);
        }
        return liste;
    }

    private static TerziFiyatKalemi kalem(String ad, String fiyat) {
        TerziFiyatKalemi kalem = new TerziFiyatKalemi();
        kalem.setAd(ad);
        kalem.setBirimFiyat(new BigDecimal(fiyat));
        kalem.setHesapBirimi(HesapBirimi.METRE);
        return kalem;
    }

    @Test
    void kopyaAyniIcerikteAmaDukkansizGelir() {
        TerziFiyatListesi ana = liste(kalem("Dikiş", "25"), kalem("Kısaltma", "40"));
        ana.setDukkan(new Dukkan());

        TerziFiyatListesi kopya = ana.kopyala();

        assertSame(ana.getTerzi(), kopya.getTerzi());
        assertNull(kopya.getDukkan());
        assertEquals(List.of("Dikiş", "Kısaltma"), kopya.getKalemler().stream().map(TerziFiyatKalemi::getAd).toList());
        assertEquals(HesapBirimi.METRE, kopya.getKalemler().get(0).getHesapBirimi());
        kopya.getKalemler().forEach(k -> assertSame(kopya, k.getListe()));
    }

    @Test
    void kopyadakiFiyatDegisinceAnaListeDegismez() {
        TerziFiyatListesi ana = liste(kalem("Dikiş", "25"));
        TerziFiyatListesi kopya = ana.kopyala();
        assertNotSame(ana.getKalemler().get(0), kopya.getKalemler().get(0));

        kopya.getKalemler().get(0).setBirimFiyat(new BigDecimal("30"));
        kopya.getKalemler().add(kalem("Yeni", "1"));

        assertEquals(new BigDecimal("25"), ana.getKalemler().get(0).getBirimFiyat());
        assertEquals(1, ana.getKalemler().size());
    }

    @Test
    void eksiklerEklenirVarOlanFiyatKorunur() {
        TerziFiyatListesi ana = liste(kalem("Dikiş", "25"), kalem("Kısaltma", "40"));
        TerziFiyatListesi dukkan = liste(kalem("Dikiş", "30"));

        dukkan.eksikleriEkle(ana);

        assertEquals(2, dukkan.getKalemler().size());
        assertEquals(new BigDecimal("30"), dukkan.getKalemler().get(0).getBirimFiyat());
        assertNotSame(ana.getKalemler().get(1), dukkan.getKalemler().get(1));
        assertSame(ana, ana.getKalemler().get(1).getListe());
    }

}
