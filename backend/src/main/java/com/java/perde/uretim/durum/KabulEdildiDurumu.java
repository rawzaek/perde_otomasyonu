package com.java.perde.uretim.durum;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uretim.enums.DikisTalebiDurumKodu;

/** Bir terzi işi aldı ve dikiyor. Artık başka terzi alamaz, patron geri çekemez. */
public class KabulEdildiDurumu implements DikisTalebiDurumu {

    @Override
    public DikisTalebiDurumKodu kod() {
        return DikisTalebiDurumKodu.KABUL_EDILDI;
    }

    @Override
    public DikisTalebiDurumu kabulEt() {
        throw new IsKuraliException("Bu iş daha önce kabul edilmiş");
    }

    @Override
    public DikisTalebiDurumu tamamla() {
        return new TamamlandiDurumu();
    }

    @Override
    public DikisTalebiDurumu geriCek() {
        throw new IsKuraliException("Terzi işi kabul etti, talep geri çekilemez");
    }

    @Override
    public DikisTalebiDurumu siparisIptalEdildi() {
        return new IptalEdildiDurumu();
    }

}
