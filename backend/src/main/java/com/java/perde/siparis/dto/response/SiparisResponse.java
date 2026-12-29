package com.java.perde.siparis.dto.response;

import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.uyelik.dto.response.AdresResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * Oluşturulan sipariş: başlık bilgileri, kalemler ve tahmini ücret (kalemlerin satış fiyatları toplamı).
 * adres: siparişin gideceği adresin açık hali. Ölçüye giden eleman müşteri kaydını göremeyebilir
 * (müşteri uçları SIPARIS_OLUSTURMA ister), bu yüzden adres siparişin içinde gelir.
 * uyarilar: sadece patrona dolu gelir (ör. kâr kuralı eksik, fiyat maliyetten hesaplandı); elemana boş liste.
 */
public record SiparisResponse(
        Long id,
        Long musteriId,
        String musteriAdSoyad,
        Long adresId,
        AdresResponse adres,      // Ölçüye gidecek kişi adresi buradan görür
        SiparisDurumKodu durum,
        boolean tadilat,          // Tadilat siparişi mi; öyleyse her kalemin tadilat alanı doludur
        String iptalGerekcesi,    // Sadece iptal edilmişse dolu
        BigDecimal tahminiUcret,  // Ölçü girildikten sonra ölçü sonrası fiyatı gösterir
        Long olcuyuAlanId,         // Ölçü girilene kadar boş
        String olcuyuAlanAdSoyad,
        List<SahaIsiResponse> sahaIsleri, // Ölçü ve montaj: ne zaman, kim gidiyor. Hiç girilmediyse boş liste
        List<SiparisKalemiResponse> kalemler,
        List<String> uyarilar
) {
}
