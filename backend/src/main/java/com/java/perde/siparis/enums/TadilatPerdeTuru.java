package com.java.perde.siparis.enums;


import java.util.List;

/** Tadilat yapılacak perdenin türü ve o türde yapılabilen işlemler. */
public enum TadilatPerdeTuru {

    KUMAS("Kumaş perde", List.of(TadilatIslemTuru.EN_KISALTMA, TadilatIslemTuru.BOY_KISALTMA,
            TadilatIslemTuru.EKSIK_DUGME, TadilatIslemTuru.TARLATAN_DEGISIMI)),
    STOR("Stor", List.of(TadilatIslemTuru.EN_KISALTMA, TadilatIslemTuru.AKSAM_DEGISIMI)), // Boyu kısaltılmaz
    JALUZI("Jaluzi", List.of(TadilatIslemTuru.BOY_KISALTMA, TadilatIslemTuru.AKSAM_DEGISIMI,
            TadilatIslemTuru.IP_DEGISIMI)); // Eni kısaltılmaz

    private final String ad;
    private final List<TadilatIslemTuru> islemler;

    TadilatPerdeTuru(String ad, List<TadilatIslemTuru> islemler) {
        this.ad = ad;
        this.islemler = islemler;
    }

    public String getAd() {
        return ad;
    }

    public List<TadilatIslemTuru> getIslemler() {
        return islemler;
    }

}
