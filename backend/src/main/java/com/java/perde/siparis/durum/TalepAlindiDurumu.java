package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;

/** Müşterinin talebi alındı; sıradaki adım ölçüye gitmek. */
public class TalepAlindiDurumu implements SiparisDurumu {

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.TALEP_ALINDI;
    }

    @Override
    public SiparisDurumu sonraki() {
        return new OlcuBekliyorDurumu();
    }

}
