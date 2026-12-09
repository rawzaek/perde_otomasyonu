package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.KumasRequest;
import com.java.perde.katalog.dto.response.KumasResponse;

import java.util.List;

/** Kumaş iş mantığı arayüzü. */
public interface KumasService {

    // Dükkana yeni kumaş ekler. Aynı kod varsa ya da tedarikçi bu dükkanın değilse hata verir.
    KumasResponse olustur(Long dukkanId, KumasRequest istek);

    // Dükkanın kumaşlarını koda göre sıralı listeler.
    List<KumasResponse> listele(Long dukkanId);

    // Dükkanın kumaşını günceller. Kumaş bu dükkanın değilse "bulunamadı" hatası verir.
    KumasResponse guncelle(Long dukkanId, Long id, KumasRequest istek);

}
