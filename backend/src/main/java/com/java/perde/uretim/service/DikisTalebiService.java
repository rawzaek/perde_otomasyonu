package com.java.perde.uretim.service;

import com.java.perde.uretim.dto.request.DikisTalebiRequest;
import com.java.perde.uretim.dto.response.DikisIsiResponse;
import com.java.perde.uretim.dto.response.DikisTalebiResponse;
import java.util.List;
import java.util.Optional;

/** Dikiş talebi iş mantığı arayüzü. */
public interface DikisTalebiService {

    // Hazırlanıyor durumundaki siparişin dikişini seçilen terzilere gönderir. Sipariş ya da terzi bu dükkanın
    // değilse 404; sipariş başka durumdaysa, kumaşlı ürünü yoksa ya da geçerli bir talebi varsa 400.
    DikisTalebiResponse gonder(Long dukkanId, Long siparisId, DikisTalebiRequest istek);

    // Siparişin iptal edilmemiş talebi; hiç gönderilmediyse boş. ucretGorunur: sadece patron için true.
    Optional<DikisTalebiResponse> siparisinTalebi(Long dukkanId, Long siparisId, boolean ucretGorunur);

    // Kimse kabul etmediyse talebi geri çeker. Terzi kabul ettiyse 400, talep yoksa 404.
    void geriCek(Long dukkanId, Long siparisId);

    // Terzinin alabileceği ve aldığı işler, en yeni üstte
    List<DikisIsiResponse> terzininIsleri(Long terziId);

    // İşi terziye verir ve ücreti sabitler. Başka terzi aldıysa ya da terzinin Dikiş fiyatı yoksa 400.
    DikisIsiResponse kabulEt(Long terziId, Long talepId);

    // Dikiş bitti. İşi alan terzi değilse 404.
    DikisIsiResponse tamamla(Long terziId, Long talepId);

    // Sipariş iptal edildiğinde çağrılır: bitmemiş talebi iptal eder.
    void siparisIptalEdildi(Long siparisId);

}
