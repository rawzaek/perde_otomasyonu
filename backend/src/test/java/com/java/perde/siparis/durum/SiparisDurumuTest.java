package com.java.perde.siparis.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
