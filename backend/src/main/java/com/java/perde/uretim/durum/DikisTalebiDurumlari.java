package com.java.perde.uretim.durum;

import com.java.perde.uretim.enums.DikisTalebiDurumKodu;

/** Veritabanındaki enum adını durum sınıfına çevirir. */
public final class DikisTalebiDurumlari {

    private DikisTalebiDurumlari() {
    }

    // switch ifadesi bütün değerleri ister: enum'a yeni değer eklenip burası unutulursa kod derlenmez
    public static DikisTalebiDurumu kodundan(DikisTalebiDurumKodu kod) {
        return switch (kod) {
            case BEKLIYOR -> new BekliyorDurumu();
            case KABUL_EDILDI -> new KabulEdildiDurumu();
            case TAMAMLANDI -> new TamamlandiDurumu();
            case IPTAL_EDILDI -> new IptalEdildiDurumu();
        };
    }

}
