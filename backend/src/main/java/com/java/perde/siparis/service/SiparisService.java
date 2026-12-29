package com.java.perde.siparis.service;

import com.java.perde.siparis.dto.request.DurumIlerletRequest;
import com.java.perde.siparis.dto.request.KalemEkleRequest;
import com.java.perde.siparis.dto.request.OlcuKaydetRequest;
import com.java.perde.siparis.dto.request.SiparisIptalRequest;
import com.java.perde.siparis.dto.request.SiparisOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisDurumResponse;
import com.java.perde.siparis.dto.response.SiparisOzetResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;

import java.util.List;
import java.util.Set;

/** Sipariş iş mantığı arayüzü. */
public interface SiparisService {

    // Siparişi kalemleri ve (varsa) tahmini ölçüleriyle kaydeder, ölçüsü olan kalemlerin fiyatını hesaplar.
    // maliyetGorunur: cevapta alış/işçilik/kâr ve patron uyarıları gösterilsin mi (sadece patron için true).
    SiparisResponse olustur(Long dukkanId, SiparisOlusturRequest istek, boolean maliyetGorunur);

    // Kalemin ölçülerini evde alınan ölçülerle değiştirir, fiyatı yeniden hesaplar, siparişin ücretini günceller.
    // Ölçüye gidecek kişi belliyse sadece o ve patron girebilir. Belli değilse ilk giren "işi alan" olur;
    // sonraki düzenlemeleri sadece o ve patron yapabilir (başkası 403).
    SiparisResponse olculeriKaydet(Long dukkanId, Long calisanId, boolean patron,
                                   Long siparisId, Long kalemId, OlcuKaydetRequest istek);

    // Siparişe kalem ekler (her oda için ayrı kalem). Sadece Talep Alındı / Ölçü Bekliyor; işi alan belliyse o ya da patron.
    SiparisResponse kalemEkle(Long dukkanId, Long calisanId, boolean patron, Long siparisId, KalemEkleRequest istek);

    // Kalemi ve ölçülerini siler, ücreti günceller. Son kalem silinemez (400). Durum ve kişi kuralları ekleme ile aynı.
    SiparisResponse kalemSil(Long dukkanId, Long calisanId, boolean patron, Long siparisId, Long kalemId);

    // Dükkanın siparişleri, en yeni üstte. durum/musteriArama boşsa süzülmez. Teslim ve iptal edilenler varsayılan gizli;
    // patron teslimEdilenler=true ile teslim edilenleri, durum süzgeciyle ikisini de görebilir; eleman hiç göremez.
    List<SiparisOzetResponse> listele(Long dukkanId, boolean patron, SiparisDurumKodu durum,
                                      String musteriArama, boolean teslimEdilenler);

    // Sipariş, kalemler ve ölçüler. Başka dükkanınsa ya da (eleman için) teslim/iptal edilmişse 404.
    SiparisResponse detay(Long dukkanId, boolean patron, Long siparisId);

    // Siparişi bir sonraki duruma geçirir. Sipariş bu dükkanın değilse ya da yoksa 404, son durumdaysa 400.
    // Eleman, şu anki durumun istediği yetkiye sahip olmalı (yoksa 403); yetkiler token'daki adlarıyla (ör. "OLCU_GIRME_DUZENLEME").
    // Başarılıysa SiparisDurumuDegisti olayı yayınlanır; calisanId olayda "değiştiren kişi" olarak taşınır.
    // Siparişin durumu istekteki beklenenDurum değilse (ekran eski kalmışsa) 400.
    SiparisDurumResponse durumIlerlet(Long dukkanId, Long calisanId, boolean patron, Set<String> yetkiler,
                                      Long siparisId, DurumIlerletRequest istek);

    // Siparişi gerekçesiyle iptal eder. Teslim edilmiş ya da zaten iptal edilmişse 400. SiparisDurumuDegisti yayınlanır.
    SiparisDurumResponse iptalEt(Long dukkanId, Long calisanId, Long siparisId, SiparisIptalRequest istek);

    // --- Modüller arası kullanım: başka modüllerin servisleri (ör. ödeme) çağırır, entity döner.
    // Çağıran tarafın @Transactional işlemi içinde kullanılmalıdır (LAZY alanlar ancak orada okunur).
    // Dükkanın siparişi; yoksa ya da başka dükkanınsa "bulunamadı" (404).
    Siparis dukkaninSiparisiniGetir(Long dukkanId, Long siparisId);

    // Aynısı, ama satırı işlem bitene kadar kilitler: çağıran bitirene kadar sipariş ilerletilemez ve iptal edilemez.
    Siparis dukkaninSiparisiniKilitle(Long dukkanId, Long siparisId);

}
