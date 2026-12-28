package com.java.perde.siparis.service;

import com.java.perde.siparis.dto.request.TadilatOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.dto.response.TadilatSecenegiResponse;

import java.util.List;

/** Tadilat siparişi iş mantığı arayüzü. Sipariş açıldıktan sonra normal siparişle aynı uçları kullanır. */
public interface TadilatService {

    // Perde türleri, yapılabilen işlemler ve dükkanın fiyatları
    List<TadilatSecenegiResponse> secenekler(Long dukkanId);

    // Sadece tadilat içeren sipariş açar; Onay Bekliyor durumuyla başlar ve fiyatı hemen bellidir.
    // Müşteri ya da adres uymuyorsa 404; işlem kurala uymuyorsa ya da fiyatı listede yoksa 400.
    SiparisResponse olustur(Long dukkanId, TadilatOlusturRequest istek, boolean maliyetGorunur);

}
