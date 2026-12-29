package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;

/** Kesin ölçü alınmayı bekliyor; ölçü gelince müşteri onayına geçer. */
public class OlcuBekliyorDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return Yetki.OLCU_GIRME_DUZENLEME; // Ölçüler girildi, müşteri onayına geçilir: ölçüyü alan ilerletir
    }

    @Override
    public boolean ilerlemekIcinOlcuGerekir() {
        return true; // Fiyatı olmayan kalemle müşteri onayına geçilmez
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.OLCU_BEKLIYOR;
    }

    @Override
    public SahaIsiTuru sahaIsiTuru() {
        return SahaIsiTuru.OLCU;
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
        return new OnayBekliyorDurumu();
    }

}
