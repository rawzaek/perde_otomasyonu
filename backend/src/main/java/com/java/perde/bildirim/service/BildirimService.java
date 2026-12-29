package com.java.perde.bildirim.service;

import com.java.perde.bildirim.dto.response.BildirimSayfasiResponse;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uyelik.entity.Calisan;

import java.util.Collection;

/** Bildirim iş mantığı arayüzü. */
public interface BildirimService {

    // Her alıcıya ayrı bildirim kaydeder; listede iki kez geçen kişiye bir tane gider. siparis boş olabilir.
    void bildir(Collection<? extends Calisan> alicilar, Siparis siparis, String metin);

    // Kişinin bildirimleri, en yeni üstte. oncekiId boşsa en yeniler, doluysa ondan eskiler gelir.
    // rol, bildirimdeki siparişi bu kişinin açıp açamayacağını belirler.
    BildirimSayfasiResponse listele(Long kisiId, String rol, Long oncekiId);

    long okunmamisSayisi(Long kisiId);

    // Bildirim başkasınınsa ya da yoksa "bulunamadı" (404).
    void okunduYap(Long kisiId, Long bildirimId);

    void hepsiniOkunduYap(Long kisiId);

}
