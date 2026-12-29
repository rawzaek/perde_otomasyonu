package com.java.perde.siparis.service;

import com.java.perde.siparis.dto.response.FabrikaListesiResponse;

import java.util.List;
import java.util.Set;

/**
 * Fabrikaya (tedarikçiye) verilecek siparişlerin listesi: müşterinin onayladığı, Hazırlanıyor durumundaki ürünler.
 * Buradaki "fabrika" kumaş firmasıdır; siparis.fabrika paketindeki Abstract Factory ile ilgisi yoktur.
 */
public interface FabrikaListesiService {

    // Tedarikçiye göre gruplanmış ürünler. verilenler: false istenecekler, true siparişi verilmiş olanlar.
    List<FabrikaListesiResponse> listele(Long dukkanId, boolean verilenler);

    // Kalemleri "sipariş verildi" işaretler ya da işareti geri alır. Hepsi ya da hiçbiri.
    // Kalem bu dükkanın değilse 404; sipariş artık Hazırlanıyor'da değilse ya da ürün zaten istenmişse 400.
    void isaretle(Long dukkanId, Set<Long> kalemIdler, boolean verildi);

    // Fabrikaya verildikten sonra siparişi iptal edilen, iptali fabrikaya henüz bildirilmemiş ürünler (tedarikçiye göre)
    List<FabrikaListesiResponse> iptaller(Long dukkanId);

    // "İptal fabrikaya bildirildi": kalemler iptal listesinden kalkar. Hepsi ya da hiçbiri.
    // Kalem bu dükkanın değilse 404; bildirilecek iptali yoksa (ör. başkası bildirdiyse) 400.
    void iptaliBildirildi(Long dukkanId, Set<Long> kalemIdler);

}
