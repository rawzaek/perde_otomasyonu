package com.java.perde.uretim.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uretim.enums.DikisTalebiDurumKodu;

/** Dikiş bitti, perde terzide hazır. Son durum: sipariş sonradan iptal edilse de terzinin ücreti geçerli kalır. */
public class TamamlandiDurumu implements DikisTalebiDurumu {

    private static final String BITTI = "Bu dikiş işi tamamlanmış";

    @Override
    public DikisTalebiDurumKodu kod() {
        return DikisTalebiDurumKodu.TAMAMLANDI;
    }

    @Override
    public DikisTalebiDurumu kabulEt() {
        throw new IsKuraliException(BITTI);
    }

    @Override
    public DikisTalebiDurumu tamamla() {
        throw new IsKuraliException(BITTI);
    }

    @Override
    public DikisTalebiDurumu geriCek() {
        throw new IsKuraliException(BITTI);
    }

    @Override
    public DikisTalebiDurumu siparisIptalEdildi() {
        return this;
    }

}
