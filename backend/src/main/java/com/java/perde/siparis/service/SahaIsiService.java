package com.java.perde.siparis.service;

import com.java.perde.siparis.dto.response.SahaIsiResponse;
import com.java.perde.siparis.enums.SahaIsiTuru;

import java.time.Instant;

/**
 * Ölçüye ve montaja ne zaman, kimin gideceği. Sipariş o işi beklemiyorsa (ör. ölçü, sadece Ölçü Bekliyor'da)
 * IsKuraliException (400), dükkanın değilse KayitBulunamadiException (404) fırlatılır.
 */
public interface SahaIsiService {

    // Randevuyu yazar ya da değiştirir; zaman null ise kaldırır
    SahaIsiResponse randevuVer(Long dukkanId, Long siparisId, SahaIsiTuru tur, Instant zaman);

    // Eleman "ben gidiyorum" der. İş başkasındaysa ya da ölçüyü başkası girdiyse 400: ilk alan gider.
    SahaIsiResponse ustlen(Long dukkanId, Long calisanId, Long siparisId, SahaIsiTuru tur);

    // Patron gidecek kişiyi seçer; iş başkasında olsa da değiştirir
    SahaIsiResponse gideniSec(Long dukkanId, Long siparisId, SahaIsiTuru tur, Long calisanId);

    // Giden kişi işi bırakır ya da patron onu işten alır; başkası denerse 403. Randevu durur.
    SahaIsiResponse birak(Long dukkanId, Long calisanId, boolean patron, Long siparisId, SahaIsiTuru tur);

}
