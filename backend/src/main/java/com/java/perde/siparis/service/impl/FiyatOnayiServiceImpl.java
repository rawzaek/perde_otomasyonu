package com.java.perde.siparis.service.impl;

import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.FiyatOnaySonucu;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.olay.MusteriFiyatiReddetti;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.service.FiyatOnayiService;
import com.java.perde.siparis.service.SiparisService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

/** Müşterinin Telegram'dan verdiği fiyat cevabını siparişe işler. */
@Service
@RequiredArgsConstructor
public class FiyatOnayiServiceImpl implements FiyatOnayiService {

    private final SiparisService siparisService;
    private final ApplicationEventPublisher olayYayinlayici;

    @Override
    @Transactional
    public FiyatOnaySonucu cevapla(Long dukkanId, Long siparisId, long sohbetId, BigDecimal fiyat, boolean onay) {
        // Kilit: aynı anda dükkan da onaylarsa ya da ölçüyü düzeltirse biri diğerinin bitmesini bekler
        Siparis siparis = siparisService.dukkaninSiparisiniKilitle(dukkanId, siparisId);
        Long musterininSohbeti = siparis.getMusteri().getTelegramSohbetId();
        if (musterininSohbeti == null || musterininSohbeti != sohbetId) {
            throw new KayitBulunamadiException("Sipariş bulunamadı"); // Başkasının siparişi onaylanamaz
        }
        if (siparis.getDurum() != SiparisDurumKodu.ONAY_BEKLIYOR) {
            return FiyatOnaySonucu.ONAY_BEKLEMIYOR;
        }
        // compareTo: 8500 ile 8500.00 aynı fiyattır, equals farklı sayardı
        if (siparis.getTahminiUcret() == null || siparis.getTahminiUcret().compareTo(fiyat) != 0) {
            return FiyatOnaySonucu.FIYAT_DEGISTI;
        }
        if (!onay) {
            olayYayinlayici.publishEvent(new MusteriFiyatiReddetti(siparisId, dukkanId));
            return FiyatOnaySonucu.REDDEDILDI;
        }
        siparis.durumuIlerlet(null); // Sıradaki durumu durum sınıfı bilir (State); teslim şekli burada sorulmaz
        olayYayinlayici.publishEvent(new SiparisDurumuDegisti(siparisId, dukkanId, SiparisDurumKodu.ONAY_BEKLIYOR,
                siparis.getDurum(), null, Instant.now())); // null: değiştiren çalışan değil, müşteri
        return FiyatOnaySonucu.ONAYLANDI;
    }

}
