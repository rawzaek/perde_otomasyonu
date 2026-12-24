package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;

/**
 * Veritabanından gelen enum adını durum sınıfına çevirir (enum -> durum nesnesi).
 * Çeviri tek yerde durur: yeni durum eklenince hem enum'a hem buraya bir satır eklenir.
 */
public final class SiparisDurumlari {

    // Sadece static metodu var; nesnesi oluşturulmasın
    private SiparisDurumlari() {
    }

    public static SiparisDurumu kodundan(SiparisDurumKodu kod) {
        switch (kod) {
            case TALEP_ALINDI:
                return new TalepAlindiDurumu();
            case OLCU_BEKLIYOR:
                return new OlcuBekliyorDurumu();
            case ONAY_BEKLIYOR:
                return new OnayBekliyorDurumu();
            case HAZIRLANIYOR:
                return new HazirlaniyorDurumu();
            case MONTAJ_BEKLIYOR:
                return new MontajBekliyorDurumu();
            case DUKKANDAN_TESLIM_BEKLIYOR:
                return new DukkandanTeslimBekliyorDurumu();
            case IPTAL_EDILDI:
                return new IptalEdildiDurumu();
            case TESLIM_EDILDI:
                return new TeslimEdildiDurumu();
            default:
                // Enum'a yeni değer eklenip buraya eklenmeyi unutulursa burası uyarır
                throw new IllegalStateException("Durum sınıfı tanımlanmamış: " + kod);
        }
    }

}
