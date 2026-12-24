package com.java.perde.siparis.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;

/** Son durum: teslim edilmiş sipariş ilerletilemez. */
public class TeslimEdildiDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return null; // Son durum: sonraki yok
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.TESLIM_EDILDI;
    }

    @Override
    public SiparisDurumu sonraki(TeslimSekli teslimSekli) {
        throw new IsKuraliException("Teslim edilmiş sipariş ilerletilemez");
    }

    @Override
    public boolean bittiMi() {
        return true;
    }

}
