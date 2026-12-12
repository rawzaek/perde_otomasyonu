package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.uyelik.enums.Yetki;

/**
 * Müşteri onayı bekleniyor. Şimdilik onaydan sonra doğrudan teslime geçer;
 * aradaki durumlar (üretimde, teslime hazır vb.) Sprint 6'da araya eklenecek.
 */
public class OnayBekliyorDurumu implements SiparisDurumu {

    @Override
    public Yetki ilerletmeYetkisi() {
        return Yetki.TESLIM_VE_MONTAJ; // Şimdilik sonraki durum Teslim Edildi; Sprint 6'da araya durumlar girince MUSTERI_FIYAT_ONAYI olacak
    }

    @Override
    public SiparisDurumKodu kod() {
        return SiparisDurumKodu.ONAY_BEKLIYOR;
    }

    @Override
    public SiparisDurumu sonraki() {
        return new TeslimEdildiDurumu();
    }

}
