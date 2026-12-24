package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;

/** Müşterinin talebi alındı; sıradaki adım ölçüye gitmek. */
public class TalepAlindiDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return Yetki.SIPARIS_OLUSTURMA; // Sipariş alındı, ölçüye gidilecek: siparişi alan ilerletir
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.TALEP_ALINDI;
    }

    @Override
    public boolean kalemDegistirilebilir() {
        return true; // Müşteri onayından önce ürün eklenip çıkarılabilir
    }

    @Override
    public boolean olcuDegistirilebilir() {
        return true;
    }

    @Override
    public SiparisDurumu sonraki(TeslimSekli teslimSekli) {
        return new OlcuBekliyorDurumu();
    }

}
