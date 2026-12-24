package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;

/** Ürün hazır, müşteri dükkandan alacak. */
public class DukkandanTeslimBekliyorDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return Yetki.TESLIM_VE_MONTAJ;
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.DUKKANDAN_TESLIM_BEKLIYOR;
    }

    @Override
    public SiparisDurumu sonraki(TeslimSekli teslimSekli) {
        return new TeslimEdildiDurumu();
    }

}
