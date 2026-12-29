package com.java.perde.bildirim.olay;

import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.uyelik.entity.Kullanici;

import java.math.BigDecimal;

/** İki dinleyicinin ortak kullandığı yazılar: sipariş, kişi, tutar ve durum adları. */
final class OlayMetinleri {

    private OlayMetinleri() {
    }

    // Ör. "12 numaralı sipariş (Ayşe Yılmaz)"
    static String siparis(Siparis siparis) {
        return siparis.getId() + " numaralı sipariş (" + kisi(siparis.getMusteri()) + ")";
    }

    static String kisi(Kullanici kisi) {
        return kisi.getAd() + " " + kisi.getSoyad();
    }

    static String tutar(BigDecimal tutar) {
        return tutar.stripTrailingZeros().toPlainString().replace('.', ',') + " TL";
    }

    // Arayüzdeki durum adlarıyla aynı. Yeni durum eklenirse bu switch derlenmez, adı unutulmaz.
    static String durum(SiparisDurumKodu durum) {
        return switch (durum) {
            case TALEP_ALINDI -> "Talep alındı";
            case OLCU_BEKLIYOR -> "Ölçü bekliyor";
            case ONAY_BEKLIYOR -> "Onay bekliyor";
            case HAZIRLANIYOR -> "Hazırlanıyor";
            case MONTAJ_BEKLIYOR -> "Montaj bekliyor";
            case DUKKANDAN_TESLIM_BEKLIYOR -> "Dükkandan teslim bekliyor";
            case TESLIM_EDILDI -> "Teslim edildi";
            case IPTAL_EDILDI -> "İptal edildi";
        };
    }

}
