package com.java.perde.siparis.olay;

import com.java.perde.siparis.enums.SiparisDurumKodu;

import java.time.Instant;

/**
 * "Siparişin durumu değişti" duyurusu (Spring event). Observer deseninin yayınlayan tarafı sipariş modülüdür:
 * kimin dinlediğini bilmez. Entity değil sadece id'ler taşınır; dinleyen gerekirse siparişi
 * SiparisService.dukkaninSiparisiniGetir ile kendi işleminde okur (LAZY alan hatası olmasın diye).
 *
 * Dinleyen taraf @TransactionalEventListener kullanmalı: kayıt kesinleştikten (commit) sonra çalışır,
 * dinleyicideki hata sipariş değişikliğini geri almaz. Dinleyici veritabanına yazacaksa
 * @Transactional(propagation = Propagation.REQUIRES_NEW) ile yeni işlem açmalıdır; yoksa yazdığı kaydedilmez.
 */
public record SiparisDurumuDegisti(
        Long siparisId,
        Long dukkanId,
        SiparisDurumKodu eskiDurum,
        SiparisDurumKodu yeniDurum,
        Long degistirenCalisanId, // Müşteri fiyatı Telegram'dan onayladıysa null
        Instant zaman
) {
}
