package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;

/** Müşterinin fiyat onayı bekleniyor. Müşteri vazgeçebilir ya da ölçü düzeltilebilir; onaylayınca üretime geçilir. */
public class OnayBekliyorDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return Yetki.MUSTERI_FIYAT_ONAYI; // Müşterinin onayını kaydeden ilerletir
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.ONAY_BEKLIYOR;
    }

    @Override
    public boolean olcuDegistirilebilir() {
        return true;
    }

    @Override
    public SiparisDurumu sonraki(TeslimSekli teslimSekli) {
        return new HazirlaniyorDurumu();
    }

}
