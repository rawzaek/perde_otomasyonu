package com.java.perde.uretim.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uretim.enums.DikisTalebiDurumKodu;

/** Talep terzilere gönderildi; ilk kabul eden alır. Patron ancak bu durumdayken geri çekebilir. */
public class BekliyorDurumu implements DikisTalebiDurumu {

    @Override
    public DikisTalebiDurumKodu kod() {
        return DikisTalebiDurumKodu.BEKLIYOR;
    }

    @Override
    public DikisTalebiDurumu kabulEt() {
        return new KabulEdildiDurumu();
    }

    @Override
    public DikisTalebiDurumu tamamla() {
        throw new IsKuraliException("Önce işi kabul etmelisiniz");
    }

    @Override
    public DikisTalebiDurumu geriCek() {
        return new IptalEdildiDurumu();
    }

    @Override
    public DikisTalebiDurumu siparisIptalEdildi() {
        return new IptalEdildiDurumu();
    }

}
