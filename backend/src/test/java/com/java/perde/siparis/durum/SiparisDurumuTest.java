package com.java.perde.siparis.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Spring ve veritabanı gerekmez: durum sınıfları ve Siparis'in durum metotları düz Java olarak denenir. */
class SiparisDurumuTest {

    private static final Set<SiparisDurumKodu> BITENLER =
            EnumSet.of(SiparisDurumKodu.TESLIM_EDILDI, SiparisDurumKodu.IPTAL_EDILDI);

    private static Siparis siparis(SiparisDurumKodu durum) {
        Siparis siparis = new Siparis();
        siparis.setDurum(durum);
        return siparis;
    }

    @Test
    void herKodKendiDurumSinifinaCevrilir() {
        // Enum'daki her değer için bir durum sınıfı olmalı ve kod() aynı değeri geri vermeli
        for (SiparisDurumKodu kod : SiparisDurumKodu.values()) {
            assertEquals(kod, SiparisDurumlari.kodundan(kod).kod());
        }
    }

    @Test
    void durumlarSiraylaIlerler() {
        assertEquals(SiparisDurumKodu.OLCU_BEKLIYOR, new TalepAlindiDurumu().sonraki(null).kod());
        assertEquals(SiparisDurumKodu.ONAY_BEKLIYOR, new OlcuBekliyorDurumu().sonraki(null).kod());
        assertEquals(SiparisDurumKodu.HAZIRLANIYOR, new OnayBekliyorDurumu().sonraki(null).kod());
        assertEquals(SiparisDurumKodu.TESLIM_EDILDI, new MontajBekliyorDurumu().sonraki(null).kod());
        assertEquals(SiparisDurumKodu.TESLIM_EDILDI, new DukkandanTeslimBekliyorDurumu().sonraki(null).kod());
    }

    @Test
    void hazirlaniyorTeslimSeklineGoreAyrilir() {
        SiparisDurumu hazirlaniyor = new HazirlaniyorDurumu();
        assertEquals(SiparisDurumKodu.MONTAJ_BEKLIYOR, hazirlaniyor.sonraki(TeslimSekli.MONTAJ).kod());
        assertEquals(SiparisDurumKodu.DUKKANDAN_TESLIM_BEKLIYOR,
                hazirlaniyor.sonraki(TeslimSekli.DUKKANDAN_TESLIM).kod());
        assertThrows(IsKuraliException.class, () -> hazirlaniyor.sonraki(null)); // Seçim zorunlu
    }

    @Test
    void bitenSiparisIlerletilemezVeIptalEdilemez() {
        for (SiparisDurumKodu kod : BITENLER) {
            Siparis siparis = siparis(kod);
            assertThrows(IsKuraliException.class, () -> siparis.durumuIlerlet(null));
            assertThrows(IsKuraliException.class, () -> siparis.iptalEt("Vazgeçti"));
            assertEquals(kod, siparis.getDurum()); // Hata olunca durum değişmez
            assertNull(siparis.getIptalGerekcesi());
        }
    }

    @Test
    void bitmemisHerDurumdanIptalEdilebilir() {
        for (SiparisDurumKodu kod : EnumSet.complementOf(EnumSet.copyOf(BITENLER))) {
            Siparis siparis = siparis(kod);
            siparis.iptalEt("Vazgeçti");
            assertEquals(SiparisDurumKodu.IPTAL_EDILDI, siparis.getDurum());
            assertEquals("Vazgeçti", siparis.getIptalGerekcesi());
        }
    }

    @Test
    void olcuMusteriOnaylayincaKilitlenir() {
        Set<SiparisDurumKodu> acik = EnumSet.of(SiparisDurumKodu.TALEP_ALINDI, SiparisDurumKodu.OLCU_BEKLIYOR,
                SiparisDurumKodu.ONAY_BEKLIYOR);
        for (SiparisDurumKodu kod : SiparisDurumKodu.values()) {
            assertEquals(acik.contains(kod), siparis(kod).olcuDegistirilebilir(), kod.name());
        }
    }

    @Test
    void kalemSadeceOnaydanOnceDegistirilebilir() {
        Set<SiparisDurumKodu> acik = EnumSet.of(SiparisDurumKodu.TALEP_ALINDI, SiparisDurumKodu.OLCU_BEKLIYOR);
        for (SiparisDurumKodu kod : SiparisDurumKodu.values()) {
            assertEquals(acik.contains(kod), siparis(kod).kalemDegistirilebilir(), kod.name());
        }
    }

    @Test
    void herDurumIlerletmekIcinGerekenYetkiyiSoyler() {
        assertEquals(Yetki.SIPARIS_OLUSTURMA, new TalepAlindiDurumu().ilerletmeYetkisi());
        assertEquals(Yetki.OLCU_GIRME_DUZENLEME, new OlcuBekliyorDurumu().ilerletmeYetkisi());
        assertEquals(Yetki.MUSTERI_FIYAT_ONAYI, new OnayBekliyorDurumu().ilerletmeYetkisi());
        assertEquals(Yetki.URUN_DURUMU_GUNCELLEME, new HazirlaniyorDurumu().ilerletmeYetkisi());
        assertEquals(Yetki.TESLIM_VE_MONTAJ, new MontajBekliyorDurumu().ilerletmeYetkisi());
        assertEquals(Yetki.TESLIM_VE_MONTAJ, new DukkandanTeslimBekliyorDurumu().ilerletmeYetkisi());
        assertNull(new TeslimEdildiDurumu().ilerletmeYetkisi()); // Son durumlardan ilerletilmez
        assertNull(new IptalEdildiDurumu().ilerletmeYetkisi());
        // Ölçü şartı sadece Ölçü Bekliyor'dan çıkarken
        for (SiparisDurumKodu kod : SiparisDurumKodu.values()) {
            assertEquals(kod == SiparisDurumKodu.OLCU_BEKLIYOR, siparis(kod).ilerlemekIcinOlcuGerekir(), kod.name());
        }
    }

    @Test
    void siparisBastanSonaIlerler() {
        Siparis siparis = new Siparis(); // Yeni sipariş TALEP_ALINDI ile başlar
        siparis.durumuIlerlet(null);
        siparis.durumuIlerlet(null);
        siparis.durumuIlerlet(null);
        siparis.durumuIlerlet(TeslimSekli.MONTAJ);
        siparis.durumuIlerlet(null);
        assertEquals(SiparisDurumKodu.TESLIM_EDILDI, siparis.getDurum());
    }

}
