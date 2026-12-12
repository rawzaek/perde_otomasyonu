package com.java.perde.siparis.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.uyelik.enums.Yetki;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Spring ve veritabanı gerekmez: durum sınıfları ve Siparis.durumuIlerlet düz Java olarak denenir. */
class SiparisDurumuTest {

    @Test
    void herKodKendiDurumSinifinaCevrilir() {
        // Enum'daki her değer için bir durum sınıfı olmalı ve kod() aynı değeri geri vermeli
        for (SiparisDurumKodu kod : SiparisDurumKodu.values()) {
            assertEquals(kod, SiparisDurumlari.kodundan(kod).kod());
        }
    }

    @Test
    void durumlarSiraylaIlerler() {
        assertEquals(SiparisDurumKodu.OLCU_BEKLIYOR, new TalepAlindiDurumu().sonraki().kod());
        assertEquals(SiparisDurumKodu.ONAY_BEKLIYOR, new OlcuBekliyorDurumu().sonraki().kod());
        assertEquals(SiparisDurumKodu.TESLIM_EDILDI, new OnayBekliyorDurumu().sonraki().kod());
    }

    @Test
    void teslimEdildiIlerletilemez() {
        assertThrows(IsKuraliException.class, () -> new TeslimEdildiDurumu().sonraki());
    }

    @Test
    void olcuSadeceTeslimdenOnceDegistirilebilir() {
        assertTrue(new TalepAlindiDurumu().olcuDegistirilebilir());
        assertTrue(new OlcuBekliyorDurumu().olcuDegistirilebilir());
        assertTrue(new OnayBekliyorDurumu().olcuDegistirilebilir());
        assertFalse(new TeslimEdildiDurumu().olcuDegistirilebilir());
    }

    @Test
    void kalemSadeceOnaydanOnceDegistirilebilir() {
        assertTrue(new TalepAlindiDurumu().kalemDegistirilebilir());
        assertTrue(new OlcuBekliyorDurumu().kalemDegistirilebilir());
        assertFalse(new OnayBekliyorDurumu().kalemDegistirilebilir());
        assertFalse(new TeslimEdildiDurumu().kalemDegistirilebilir());
    }

    @Test
    void herDurumIlerletmekIcinGerekenYetkiyiSoyler() {
        assertEquals(Yetki.SIPARIS_OLUSTURMA, new TalepAlindiDurumu().ilerletmeYetkisi());
        assertEquals(Yetki.OLCU_GIRME_DUZENLEME, new OlcuBekliyorDurumu().ilerletmeYetkisi());
        assertEquals(Yetki.TESLIM_VE_MONTAJ, new OnayBekliyorDurumu().ilerletmeYetkisi());
        assertNull(new TeslimEdildiDurumu().ilerletmeYetkisi()); // Son durumdan ilerletilmez
        assertTrue(new OlcuBekliyorDurumu().ilerlemekIcinOlcuGerekir());
        assertFalse(new TalepAlindiDurumu().ilerlemekIcinOlcuGerekir());
    }

    @Test
    void siparisBastanSonaIlerlerVeSondaDurur() {
        Siparis siparis = new Siparis(); // Yeni sipariş TALEP_ALINDI ile başlar
        siparis.durumuIlerlet();
        siparis.durumuIlerlet();
        siparis.durumuIlerlet();
        assertEquals(SiparisDurumKodu.TESLIM_EDILDI, siparis.getDurum());

        // Son durumda hata fırlar ve durum değişmez
        assertThrows(IsKuraliException.class, siparis::durumuIlerlet);
        assertEquals(SiparisDurumKodu.TESLIM_EDILDI, siparis.getDurum());
    }

}
