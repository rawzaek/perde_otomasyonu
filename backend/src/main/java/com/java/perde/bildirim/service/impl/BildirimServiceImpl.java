package com.java.perde.bildirim.service.impl;

import com.java.perde.bildirim.dto.response.BildirimResponse;
import com.java.perde.bildirim.dto.response.BildirimSayfasiResponse;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import org.springframework.data.domain.Limit;
import java.util.List;
import com.java.perde.bildirim.entity.Bildirim;
import com.java.perde.bildirim.mesaj.BildirimMesaji;
import com.java.perde.bildirim.repository.BildirimRepository;
import com.java.perde.bildirim.service.BildirimService;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uyelik.entity.Calisan;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Bildirimleri kaydeder ve her biri için dışarı gönderilecek mesajı duyurur (MesajDinleyici gönderir). */
@Service
@RequiredArgsConstructor
public class BildirimServiceImpl implements BildirimService {

    private static final Limit SAYFA = Limit.of(20);

    private final BildirimRepository bildirimRepository;
    private final ApplicationEventPublisher olayYayinlayici;

    @Override
    @Transactional
    public void bildir(Collection<? extends Calisan> alicilar, Siparis siparis, String metin) {
        Set<Long> yazilanlar = new HashSet<>();
        for (Calisan alici : alicilar) {
            if (!yazilanlar.add(alici.getId())) {
                continue; // Bu kişiye zaten yazıldı (ör. ölçüyü alan kişi aynı zamanda patron)
            }
            Bildirim bildirim = new Bildirim();
            bildirim.setAlici(alici);
            bildirim.setSiparis(siparis);
            bildirim.setMetin(metin);
            bildirimRepository.save(bildirim);
            olayYayinlayici.publishEvent(new BildirimMesaji(
                    alici.getAd() + " " + alici.getSoyad(), alici.getTelegramSohbetId(), metin));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public BildirimSayfasiResponse listele(Long kisiId, String rol, Long oncekiId) {
        List<Bildirim> bildirimler = bildirimRepository.findByAliciIdAndIdLessThanOrderByIdDesc(
                kisiId, oncekiId == null ? Long.MAX_VALUE : oncekiId, SAYFA);
        List<BildirimResponse> cevaplar = bildirimler.stream()
                .map(b -> new BildirimResponse(b.getId(), b.getMetin(), acilabilenSiparis(b.getSiparis(), rol),
                        b.isOkundu(), b.getOlusturulmaZamani()))
                .toList();
        // Sayfa dolduysa daha eskisi olabilir
        return new BildirimSayfasiResponse(cevaplar, bildirimler.size() == SAYFA.max());
    }

    // Terzi sipariş sayfasını, eleman da teslim ya da iptal edilmiş siparişi göremez; onlara açılmayan bağlantı verilmez.
    private static Long acilabilenSiparis(Siparis siparis, String rol) {
        if (siparis == null || "TERZI".equals(rol) || ("ELEMAN".equals(rol) && siparis.bittiMi())) {
            return null;
        }
        return siparis.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public long okunmamisSayisi(Long kisiId) {
        return bildirimRepository.countByAliciIdAndOkunduFalse(kisiId);
    }

    @Override
    @Transactional
    public void okunduYap(Long kisiId, Long bildirimId) {
        bildirimRepository.findByIdAndAliciId(bildirimId, kisiId)
                .orElseThrow(() -> new KayitBulunamadiException("Bildirim bulunamadı"))
                .setOkundu(true); // save çağrılmaz: Hibernate işlem sonunda kendisi günceller
    }

    @Override
    @Transactional
    public void hepsiniOkunduYap(Long kisiId) {
        bildirimRepository.hepsiniOkunduYap(kisiId);
    }

}
