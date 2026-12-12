package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;

/** Kesin ölçü alınmayı bekliyor; ölçü gelince müşteri onayına geçer. */
public class OlcuBekliyorDurumu implements SiparisDurumu {

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.OLCU_BEKLIYOR;
    }

    @Override
    public SiparisDurumu sonraki() {
        return new OnayBekliyorDurumu();
    }

}
