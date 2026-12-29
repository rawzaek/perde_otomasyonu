package com.java.perde.siparis.dto.response;

import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.enums.UrunAilesi;

import com.java.perde.siparis.enums.TadilatPerdeTuru;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Siparişin bir kalemi. alisFiyati, iscilikUcreti ve karTutari sadece patrona gösterilir;
 * eleman için boş (null) döner (karar notları: eleman alış fiyatını ve kârı göremez).
 * Tadilatta katalogdan seçim olmadığı için katalogKalemiId boştur, katalogKalemiAd perdenin türünü yazar.
 */
public record SiparisKalemiResponse(
        Long id,
        Long urunTuruId,
        String urunTuruAd,
        UrunAilesi aile,
        Long katalogKalemiId,
        String katalogKalemiAd,
        String odaAdi,
        StorTuru storTuru,
        BigDecimal kumasMetresi,
        BigDecimal alisFiyati,
        BigDecimal iscilikUcreti,
        BigDecimal karTutari,
        BigDecimal satisFiyati,
        List<OlcuResponse> olculer, // Ölçü girilmediyse boş liste
        TadilatResponse tadilat, // Sadece tadilat kaleminde dolu
        Instant fabrikaSiparisZamani, // Tedarikçiye sipariş verildiyse ne zaman
        boolean fabrikaIptaliBekliyor // Sipariş iptal edildi ama fabrikaya henüz bildirilmedi
) {

    // Terzinin işi mi: kumaşlı ürünün dikişi ya da kumaş perdenin tadilatı. Stor, jaluzi ve korniş gitmez.
    public boolean terziyeGider() {
        return aile == UrunAilesi.KUMASLI || (tadilat != null && tadilat.perdeTuru() == TadilatPerdeTuru.KUMAS);
    }

}
