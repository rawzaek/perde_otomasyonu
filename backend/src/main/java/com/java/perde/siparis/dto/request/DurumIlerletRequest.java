package com.java.perde.siparis.dto.request;

import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import jakarta.validation.constraints.NotNull;

/**
 * Durum ilerletme isteği.
 * beklenenDurum: kullanıcının ekranda gördüğü durum. Sipariş bu arada değiştiyse istek reddedilir;
 * böylece eski kalmış bir ekran siparişi yanlışlıkla bir adım fazla ilerletemez.
 * teslimSekli: sadece Hazırlanıyor durumundan çıkarken gerekir.
 */
public record DurumIlerletRequest(
        @NotNull(message = "Beklenen durum boş olamaz")
        SiparisDurumKodu beklenenDurum,

        TeslimSekli teslimSekli
) {
}
