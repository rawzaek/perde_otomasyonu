package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.DavetKoduOlusturRequest;
import com.java.perde.uyelik.dto.response.DavetKoduResponse;

import java.util.List;

/** Davet kodu iş mantığı arayüzü. */
public interface DavetKoduService {

    // Verilen dükkan için davet kodu üretir. Terzi koduna yetki verilirse IsKuraliException fırlatır.
    DavetKoduResponse olustur(Long dukkanId, DavetKoduOlusturRequest istek);

    // Dükkanın bütün davet kodları (geçerli, kullanılmış, iptal edilmiş, süresi dolmuş), en yeni üstte.
    List<DavetKoduResponse> listele(Long dukkanId);

    // Kullanılmamış kodu iptal eder. Kod kullanılmış ya da zaten iptal edilmişse IsKuraliException, başka dükkanınsa 404.
    DavetKoduResponse iptalEt(Long dukkanId, Long davetId);

}
