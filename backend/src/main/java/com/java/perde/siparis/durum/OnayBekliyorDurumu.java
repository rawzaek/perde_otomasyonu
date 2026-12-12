package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;

/**
 * Müşteri onayı bekleniyor. Şimdilik onaydan sonra doğrudan teslime geçer;
 * aradaki durumlar (üretimde, teslime hazır vb.) Sprint 6'da araya eklenecek.
 */
public class OnayBekliyorDurumu implements SiparisDurumu {

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.ONAY_BEKLIYOR;
    }

    @Override
    public SiparisDurumu sonraki() {
        return new TeslimEdildiDurumu();
    }

}
