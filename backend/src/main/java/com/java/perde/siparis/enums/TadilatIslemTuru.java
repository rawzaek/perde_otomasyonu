package com.java.perde.siparis.enums;

/**
 * Tadilatta yapılabilen işlemler. ad: ekranda görünen isim ve fiyatın arandığı satır; müşteri fiyatı dükkanın
 * dahili fiyat listesinde, terzinin ücreti terzinin fiyat listesinde bu adla bulunur ("Dikiş" kuralının aynısı).
 */
public enum TadilatIslemTuru {

    EN_KISALTMA("En kısaltma", true),
    BOY_KISALTMA("Boy kısaltma", true),
    EKSIK_DUGME("Eksik düğme", false),
    TARLATAN_DEGISIMI("Tarlatan değişimi", false),
    AKSAM_DEGISIMI("Aksam değişimi", false),
    IP_DEGISIMI("İp değişimi", false);

    private final String ad;
    private final boolean olcuGerekir; // Kısaltmada perdenin yeni ölçüsü (cm) yazılmalı

    TadilatIslemTuru(String ad, boolean olcuGerekir) {
        this.ad = ad;
        this.olcuGerekir = olcuGerekir;
    }

    public String getAd() {
        return ad;
    }

    public boolean isOlcuGerekir() {
        return olcuGerekir;
    }

    // Aynı perdede birlikte yapılamayan işlem; yoksa null
    public TadilatIslemTuru birlikteSecilemeyen() {
        return switch (this) {
            case EKSIK_DUGME -> TARLATAN_DEGISIMI;
            case TARLATAN_DEGISIMI -> EKSIK_DUGME;
            default -> null;
        };
    }

}
