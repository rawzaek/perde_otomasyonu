package com.java.perde.bildirim.olay;

import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.uyelik.entity.Kullanici;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Dinleyicilerin ortak kullandığı yazılar: sipariş, kişi, tutar, zaman ve durum adları. */
final class OlayMetinleri {

    private static final Locale TURKCE = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter ZAMAN =
            DateTimeFormatter.ofPattern("d MMMM EEEE, 'saat' HH:mm", TURKCE).withZone(ZoneId.of("Europe/Istanbul"));

    private OlayMetinleri() {
    }

    // Ör. "12 numaralı sipariş (Ayşe Yılmaz)"
    static String siparis(Siparis siparis) {
        return siparis.getId() + " numaralı sipariş (" + kisi(siparis.getMusteri()) + ")";
    }

    static String kisi(Kullanici kisi) {
        return kisi.getAd() + " " + kisi.getSoyad();
    }

    // Ör. "2.000 TL", "1.250,5 TL"
    static String tutar(BigDecimal tutar) {
        return new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(TURKCE)).format(tutar) + " TL";
    }

    // Türkiye saatiyle, ör. "3 Ocak Pazar, saat 14:00"
    static String zaman(Instant zaman) {
        return ZAMAN.format(zaman);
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
