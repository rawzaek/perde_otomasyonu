package com.java.perde.uretim.ucret;

import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.siparis.dto.response.SiparisKalemiResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.dto.response.TadilatResponse;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TadilatIslemTuru;
import com.java.perde.siparis.enums.TadilatPerdeTuru;
import com.java.perde.uretim.entity.TerziFiyatKalemi;
import com.java.perde.uretim.entity.TerziFiyatListesi;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Terzinin ücreti: normal dikişte metreyle, tadilatta işlem başına. */
class TerziUcretHesabiTest {

    private static final BigDecimal METRE = new BigDecimal("7.55");
    private final TerziFiyatListesi liste = new TerziFiyatListesi();

    private void fiyat(String ad, String tutar, HesapBirimi birim) {
        TerziFiyatKalemi kalem = new TerziFiyatKalemi();
        kalem.setAd(ad);
        kalem.setBirimFiyat(new BigDecimal(tutar));
        kalem.setHesapBirimi(birim);
        liste.getKalemler().add(kalem);
    }

    private static SiparisKalemiResponse perde(TadilatPerdeTuru tur, TadilatIslemTuru islem, int adet) {
        return new SiparisKalemiResponse(1L, 1L, "Tadilat", UrunAilesi.TADILAT, null, tur.getAd(), "Salon", null, null,
                null, null, null, BigDecimal.TEN, List.of(), new TadilatResponse(tur, null,
                List.of(new TadilatResponse.Islem(1L, islem, islem.getAd(), adet, null, BigDecimal.TEN, BigDecimal.TEN))), null, false);
    }

    private static SiparisResponse siparis(boolean tadilat, SiparisKalemiResponse... kalemler) {
        return new SiparisResponse(1L, 1L, "A B", 1L, null, SiparisDurumKodu.HAZIRLANIYOR, tadilat, null, null, null, null,
                List.of(), List.of(kalemler), List.of());
    }

    @Test
    void dikisMetreyleCarpilirKurusaYuvarlanir() {
        fiyat("Dikiş", "25.50", HesapBirimi.METRE);
        TerziUcretHesabi hesap = TerziUcretHesabi.hesapla(Optional.of(liste), siparis(false), METRE);
        assertEquals(new BigDecimal("192.53"), hesap.ucret()); // 7,55 x 25,50 = 192,525
        assertEquals(new BigDecimal("25.50"), hesap.birimFiyat());
    }

    @Test
    void metreBasiOlmayanDikisSayilmaz() {
        fiyat("Dikiş", "25.50", HesapBirimi.ADET);
        assertEquals(List.of("Dikiş"), TerziUcretHesabi.hesapla(Optional.of(liste), siparis(false), METRE).eksikFiyatlar());
        assertEquals(List.of("Dikiş"), TerziUcretHesabi.hesapla(Optional.empty(), siparis(false), METRE).eksikFiyatlar());
    }

    @Test
    void tadilattaKumasPerdeIslemleriToplanirStorSayilmaz() {
        fiyat("boy kısaltma", "40", HesapBirimi.PERDE);
        fiyat("Eksik düğme", "2.5", HesapBirimi.DUGME);
        TerziUcretHesabi hesap = TerziUcretHesabi.hesapla(Optional.of(liste), siparis(true,
                perde(TadilatPerdeTuru.KUMAS, TadilatIslemTuru.BOY_KISALTMA, 2),
                perde(TadilatPerdeTuru.KUMAS, TadilatIslemTuru.EKSIK_DUGME, 3),
                perde(TadilatPerdeTuru.STOR, TadilatIslemTuru.AKSAM_DEGISIMI, 1)), BigDecimal.ZERO);
        assertEquals(new BigDecimal("87.50"), hesap.ucret());
        assertNull(hesap.birimFiyat());
    }

    @Test
    void tadilattaEksikYaDaMetreBasiFiyatBirKezYazilir() {
        fiyat("Boy kısaltma", "40", HesapBirimi.METRE);
        SiparisKalemiResponse boy = perde(TadilatPerdeTuru.KUMAS, TadilatIslemTuru.BOY_KISALTMA, 2);
        TerziUcretHesabi hesap = TerziUcretHesabi.hesapla(Optional.of(liste), siparis(true, boy, boy), BigDecimal.ZERO);
        assertEquals(List.of("Boy kısaltma"), hesap.eksikFiyatlar());
        assertNull(hesap.ucret());
    }

}
