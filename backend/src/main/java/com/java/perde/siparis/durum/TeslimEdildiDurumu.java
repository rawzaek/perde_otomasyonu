package com.java.perde.siparis.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.enums.SiparisDurumKodu;

/** Son durum: teslim edilmiş sipariş ilerletilemez. */
public class TeslimEdildiDurumu implements SiparisDurumu {

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.TESLIM_EDILDI;
    }

    @Override
    public SiparisDurumu sonraki() {
        throw new IsKuraliException("Teslim edilmiş sipariş ilerletilemez");
    }

}
