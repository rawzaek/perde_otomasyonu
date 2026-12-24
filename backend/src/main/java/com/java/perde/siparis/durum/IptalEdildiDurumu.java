package com.java.perde.siparis.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.enums.Yetki;

/** Son durum: iptal edilmiş sipariş ilerletilemez. Buraya sonraki() ile değil Siparis.iptalEt ile gelinir. */
public class IptalEdildiDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return null;
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.IPTAL_EDILDI;
    }

    @Override
    public SiparisDurumu sonraki(TeslimSekli teslimSekli) {
        throw new IsKuraliException("İptal edilmiş sipariş ilerletilemez");
    }

    @Override
    public boolean bittiMi() {
        return true;
    }

}
