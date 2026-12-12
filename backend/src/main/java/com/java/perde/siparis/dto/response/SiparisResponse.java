package com.java.perde.siparis.dto.response;

import com.java.perde.siparis.enums.SiparisDurumKodu;

import java.math.BigDecimal;
import java.util.List;

/**
 * Oluşturulan sipariş: başlık bilgileri, kalemler ve tahmini ücret (kalemlerin satış fiyatları toplamı).
 * uyarilar: sadece patrona dolu gelir (ör. kâr kuralı eksik, fiyat maliyetten hesaplandı); elemana boş liste.
 */
public record SiparisResponse(
        Long id,
        Long musteriId,
        String musteriAdSoyad,
        Long adresId,
        SiparisDurumKodu durum,
        BigDecimal tahminiUcret,  // Ölçü girildikten sonra ölçü sonrası fiyatı gösterir
        Long olcuyuAlanId,         // Ölçü girilene kadar boş
        String olcuyuAlanAdSoyad,
        List<SiparisKalemiResponse> kalemler,
        List<String> uyarilar
) {
}
