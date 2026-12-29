package com.java.perde.siparis.dto.response;

import com.java.perde.katalog.enums.StorTuru;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Bir tedarikçiden istenecek (ya da istenmiş) ürünler. Alış fiyatı bilerek yok: listeyi eleman da görür. */
public record FabrikaListesiResponse(
        Long tedarikciId,
        String tedarikciAd,
        String tedarikciTelefon,
        List<Urun> urunler
) {

    /** Katalogdaki bir kumaş ya da model ve onu bekleyen siparişler. */
    public record Urun(
            String kod,
            String ad,
            BigDecimal toplamMetre,  // Sadece kumaşta: kalemlerin kumaş metresi toplamı
            Integer adet,            // Stor, jaluzi ve kornişte: ölçü (cam) sayısı
            List<Kalem> kalemler
    ) {
    }

    public record Kalem(
            Long kalemId,
            Long siparisId,
            String musteriAdSoyad,
            String odaAdi,
            String urunTuruAd,
            StorTuru storTuru,
            BigDecimal kumasMetresi, // Sadece kumaşta
            List<OlcuResponse> olculer,
            Instant siparisZamani    // Fabrikaya sipariş verilen an; verilmediyse boş
    ) {
    }

}
