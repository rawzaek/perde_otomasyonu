package com.java.perde.bildirim.mesaj;

import com.java.perde.bildirim.mesaj.BildirimMesaji.Buton;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fiyat mesajındaki butonların taşıdığı bilgi, ör. "fiyat:evet:5:42:8500.00". Telegram butona basılınca bu yazıyı
 * olduğu gibi geri gönderir. Fiyat da içindedir: sonradan değişirse eski mesajdaki buton yeni fiyatı onaylayamaz.
 */
public record FiyatCevabi(boolean onay, Long dukkanId, Long siparisId, BigDecimal fiyat) {

    private static final Pattern BICIM = Pattern.compile("fiyat:(evet|hayir):(\\d{1,18}):(\\d{1,18}):(\\d{1,10}(?:\\.\\d{1,2})?)");

    public static List<Buton> butonlar(Long dukkanId, Long siparisId, BigDecimal fiyat) {
        return List.of(new Buton("Onaylıyorum", new FiyatCevabi(true, dukkanId, siparisId, fiyat).yazi()),
                new Buton("Onaylamıyorum", new FiyatCevabi(false, dukkanId, siparisId, fiyat).yazi()));
    }

    // Telegram en fazla 64 bayt kabul eder; bu yazı en uzun hâliyle bile sığar
    private String yazi() {
        return "fiyat:" + (onay ? "evet" : "hayir") + ":" + dukkanId + ":" + siparisId + ":" + fiyat.toPlainString();
    }

    // Tanınmayan yazıda boş döner
    static Optional<FiyatCevabi> oku(String yazi) {
        Matcher parca = BICIM.matcher(yazi == null ? "" : yazi);
        if (!parca.matches()) {
            return Optional.empty();
        }
        return Optional.of(new FiyatCevabi(parca.group(1).equals("evet"), Long.valueOf(parca.group(2)),
                Long.valueOf(parca.group(3)), new BigDecimal(parca.group(4))));
    }

}
