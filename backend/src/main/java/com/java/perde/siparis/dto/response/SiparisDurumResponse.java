package com.java.perde.siparis.dto.response;

import com.java.perde.siparis.enums.SiparisDurumKodu;

/** Durum ilerletme sonucu: hangi durumdan hangisine geçildi. */
public record SiparisDurumResponse(
        Long siparisId,
        SiparisDurumKodu oncekiDurum,
        SiparisDurumKodu yeniDurum
) {
}
