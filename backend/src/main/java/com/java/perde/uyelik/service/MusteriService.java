package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.AdresRequest;
import com.java.perde.uyelik.dto.request.MusteriGuncelleRequest;
import com.java.perde.uyelik.dto.request.MusteriKaydiRequest;
import com.java.perde.uyelik.dto.response.MusteriResponse;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Musteri;

import java.util.List;

/** Müşteri iş mantığı arayüzü. */
public interface MusteriService {

    // Müşteriyi ve adreslerini verilen dükkana kaydeder.
    MusteriResponse olustur(Long dukkanId, MusteriKaydiRequest istek);

    // Dükkanın müşterileri, adresleriyle. ad: ad ya da soyad içinde, meslek: meslek içinde arar (ikisi de isteğe bağlı,
    // Türkçe büyük/küçük harf duyarsız).
    List<MusteriResponse> listele(Long dukkanId, String ad, String meslek);

    // Tek müşteri, adresleriyle. Başka dükkanınsa ya da yoksa 404.
    MusteriResponse detay(Long dukkanId, Long musteriId);

    // Müşterinin bilgilerini günceller (adresler değişmez). Başka dükkanınsa ya da yoksa 404.
    MusteriResponse guncelle(Long dukkanId, Long musteriId, MusteriGuncelleRequest istek);

    // Müşteriye yeni adres ekler, güncel müşteriyi döner. Başka dükkanınsa ya da yoksa 404.
    MusteriResponse adresEkle(Long dukkanId, Long musteriId, AdresRequest istek);

    // --- Modüller arası kullanım: başka modüllerin servisleri (ör. sipariş) çağırır, entity döner.
    // Çağıran tarafın @Transactional işlemi içinde kullanılmalıdır (LAZY alanlar ancak orada okunur).
    // Dükkanın müşterisi; yoksa ya da başka dükkanınsa "bulunamadı" (404).
    Musteri dukkaninMusterisiniGetir(Long dukkanId, Long musteriId);

    // Müşterinin kendi adresi; adres yoksa ya da başka müşterininse "bulunamadı" (404).
    Adres musterininAdresiniGetir(Long musteriId, Long adresId);

}
