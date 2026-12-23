package com.java.perde.finans.service;

import com.java.perde.finans.dto.request.GiderRequest;
import com.java.perde.finans.dto.request.MaasOdemesiRequest;
import com.java.perde.finans.dto.request.MaasRequest;
import com.java.perde.finans.dto.response.FinansRaporuResponse;
import com.java.perde.finans.dto.response.GiderResponse;
import com.java.perde.finans.dto.response.MaasDurumuResponse;

import java.time.YearMonth;
import java.util.List;

/** Gider, maaş ve finans raporu iş mantığı arayüzü. */
public interface FinansService {

    // Seçilen ayın giderleri, en yeni üstte
    List<GiderResponse> giderleriListele(Long dukkanId, YearMonth ay);

    GiderResponse giderEkle(Long dukkanId, GiderRequest istek);

    GiderResponse giderGuncelle(Long dukkanId, Long giderId, GiderRequest istek);

    void giderSil(Long dukkanId, Long giderId);

    // Dükkanın bütün elemanlarının o aydaki maaşı, ödenen ve kalan
    List<MaasDurumuResponse> maaslariListele(Long dukkanId, YearMonth ay);

    // Maaşı verilen aydan itibaren geçerli yapar; aynı ay için ikinci kez gönderilirse o ayın tutarını düzeltir.
    void maasBelirle(Long dukkanId, Long elemanId, MaasRequest istek);

    // Maaş ya da avans öder. O ayın maaşı tanımlı değilse ya da toplam maaşı aşarsa 400.
    void maasOde(Long dukkanId, Long elemanId, MaasOdemesiRequest istek);

    // Yanlış girilen maaş/avans ödemesini siler
    void maasOdemesiSil(Long dukkanId, Long odemeId);

    FinansRaporuResponse aylikRapor(Long dukkanId, YearMonth ay);

}
