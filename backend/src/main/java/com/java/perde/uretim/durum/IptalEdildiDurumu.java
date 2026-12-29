package com.java.perde.uretim.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uretim.enums.DikisTalebiDurumKodu;

/** Talep iptal edildi. Son durum; patron isterse siparişi terzilere yeni bir taleple gönderir. */
public class IptalEdildiDurumu implements DikisTalebiDurumu {

    private static final String IPTAL = "Bu dikiş talebi iptal edilmiş";

    @Override
    public DikisTalebiDurumKodu kod() {
        return DikisTalebiDurumKodu.IPTAL_EDILDI;
    }

    @Override
    public DikisTalebiDurumu kabulEt() {
        throw new IsKuraliException(IPTAL);
    }

    @Override
    public DikisTalebiDurumu tamamla() {
        throw new IsKuraliException(IPTAL);
    }

    @Override
    public DikisTalebiDurumu geriCek() {
        throw new IsKuraliException(IPTAL);
    }

    @Override
    public DikisTalebiDurumu siparisIptalEdildi() {
        return this;
    }

}
