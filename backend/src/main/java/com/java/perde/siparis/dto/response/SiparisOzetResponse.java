package com.java.perde.siparis.dto.response;

import com.java.perde.siparis.enums.SiparisDurumKodu;

import java.math.BigDecimal;
import java.time.Instant;

/** Sipariş listesindeki bir satır. Ayrıntılar (kalemler, ölçüler) detay uç noktasından okunur. */
public record SiparisOzetResponse(
        Long id,
        Long musteriId,
        String musteriAdSoyad,
        SiparisDurumKodu durum,
        boolean tadilat,
        BigDecimal tahminiUcret,
        long kalemSayisi,
        Instant olusturulmaZamani,
        SahaIsiResponse sahaIsi   // Şu an beklenen ölçü ya da montajın randevusu ve gideni; hiç girilmediyse boş
) {
}
