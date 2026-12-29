package com.java.perde.uretim.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uretim.entity.DikisTalebi;
import com.java.perde.uretim.enums.DikisTalebiDurumKodu;
import com.java.perde.uyelik.entity.Terzi;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.java.perde.uretim.enums.DikisTalebiDurumKodu.BEKLIYOR;
import static com.java.perde.uretim.enums.DikisTalebiDurumKodu.IPTAL_EDILDI;
import static com.java.perde.uretim.enums.DikisTalebiDurumKodu.KABUL_EDILDI;
import static com.java.perde.uretim.enums.DikisTalebiDurumKodu.TAMAMLANDI;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Dikiş talebinin durum kuralları. Spring ve veritabanı gerekmez. */
class DikisTalebiDurumuTest {

    private static DikisTalebi talep(DikisTalebiDurumKodu durum) {
        DikisTalebi talep = new DikisTalebi();
        talep.setDurum(durum);
        talep.setKumasMetresi(new BigDecimal("7.55"));
        return talep;
    }

    private static void kabul(DikisTalebi talep, String fiyat) {
        talep.kabulEt(new Terzi(), new BigDecimal(fiyat));
    }

    @Test
    void kabulEdilinceUcretSabitlenir() {
        DikisTalebi talep = talep(BEKLIYOR);
        kabul(talep, "25.50");
        assertEquals(KABUL_EDILDI, talep.getDurum());
        assertEquals(new BigDecimal("192.53"), talep.getUcret()); // 7,55 x 25,50 = 192,525
        talep.tamamla();
        assertEquals(TAMAMLANDI, talep.getDurum());
    }

    @Test
    void ikinciKabulReddedilirIlkUcretKalir() {
        DikisTalebi talep = talep(BEKLIYOR);
        kabul(talep, "10");
        assertThrows(IsKuraliException.class, () -> kabul(talep, "99"));
        assertEquals(new BigDecimal("75.50"), talep.getUcret());
    }

    @Test
    void yalnizBekleyenTalepGeriCekilir() {
        DikisTalebi bekleyen = talep(BEKLIYOR);
        bekleyen.geriCek();
        assertEquals(IPTAL_EDILDI, bekleyen.getDurum());
        for (DikisTalebiDurumKodu durum : new DikisTalebiDurumKodu[]{KABUL_EDILDI, TAMAMLANDI, IPTAL_EDILDI}) {
            DikisTalebi talep = talep(durum);
            assertThrows(IsKuraliException.class, talep::geriCek);
            assertEquals(durum, talep.getDurum());
        }
    }

    @Test
    void kabulEdilmedenYaDaIptaldenSonraTamamlanamaz() {
        for (DikisTalebiDurumKodu durum : new DikisTalebiDurumKodu[]{BEKLIYOR, TAMAMLANDI, IPTAL_EDILDI}) {
            DikisTalebi talep = talep(durum);
            assertThrows(IsKuraliException.class, talep::tamamla);
            assertNull(talep.getTamamlanmaZamani());
        }
        assertThrows(IsKuraliException.class, () -> kabul(talep(IPTAL_EDILDI), "10"));
    }

    @Test
    void siparisIptalindeBitmemisIptalOlurBitmisKalir() {
        for (DikisTalebiDurumKodu durum : DikisTalebiDurumKodu.values()) {
            DikisTalebi talep = talep(durum);
            talep.siparisIptalEdildi();
            assertEquals(durum == TAMAMLANDI ? TAMAMLANDI : IPTAL_EDILDI, talep.getDurum());
        }
    }

}
