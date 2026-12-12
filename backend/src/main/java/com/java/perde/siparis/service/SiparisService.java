package com.java.perde.siparis.service;

import com.java.perde.siparis.dto.request.SiparisOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisDurumResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;

/** Sipariş iş mantığı arayüzü. */
public interface SiparisService {

    // Siparişi kalemleri ve tahmini ölçüleriyle kaydeder, her kalemin fiyatını hesaplar.
    // maliyetGorunur: cevapta alış/işçilik/kâr gösterilsin mi (sadece patron için true).
    SiparisResponse olustur(Long dukkanId, SiparisOlusturRequest istek, boolean maliyetGorunur);

    // Siparişi bir sonraki duruma geçirir. Sipariş bu dükkanın değilse ya da yoksa 404, son durumdaysa 400.
    SiparisDurumResponse durumIlerlet(Long dukkanId, Long siparisId);

}
