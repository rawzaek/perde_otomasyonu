package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;

/** Ürün hazır, ekip eve gidip takacak. */
public class MontajBekliyorDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return Yetki.TESLIM_VE_MONTAJ;
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.MONTAJ_BEKLIYOR;
    }

    @Override
    public SahaIsiTuru sahaIsiTuru() {
        return SahaIsiTuru.MONTAJ;
    }

    @Override
    public SiparisDurumu sonraki(TeslimSekli teslimSekli) {
        return new TeslimEdildiDurumu();
    }

}
