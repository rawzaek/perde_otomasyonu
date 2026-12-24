package com.java.perde.siparis.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;

/** Müşteri onayladı, ürün hazırlanıyor (kumaş, dikiş, stor/jaluzi üretimi). Hazır olunca teslim şekline göre ikiye ayrılır. */
public class HazirlaniyorDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return Yetki.URUN_DURUMU_GUNCELLEME;
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.HAZIRLANIYOR;
    }

    @Override
    public SiparisDurumu sonraki(TeslimSekli teslimSekli) {
        if (teslimSekli == null) {
            throw new IsKuraliException("Teslim şekli seçilmeli: montaj ya da dükkandan teslim");
        }
        return teslimSekli == TeslimSekli.MONTAJ ? new MontajBekliyorDurumu() : new DukkandanTeslimBekliyorDurumu();
    }

}
