package com.java.perde.bildirim.olay;

import com.java.perde.bildirim.mesaj.BildirimMesaji;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.olay.SiparisOlusturuldu;
import com.java.perde.siparis.service.SiparisService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Aynı olayların üçüncü gözlemcisi: müşteriye Telegram mesajı gönderir. Müşteri uygulamaya giriş yapmadığı için
 * zile bildirim yazılmaz. Telegram'ını bağlamamış müşteriye mesaj gitmez (TelegramMesajAdapter atlar).
 */
@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW) // Asıl işlem bitti; sipariş ve müşteri yeni işlemde okunur
public class MusteriMesajDinleyici {

    private final SiparisService siparisService;
    private final ApplicationEventPublisher olayYayinlayici;

    @TransactionalEventListener
    public void siparisOlusturuldu(SiparisOlusturuldu olay) {
        gonder(olay.dukkanId(), olay.siparisId(), olay.tadilat() ? "tadilat siparişiniz alındı." : "siparişiniz alındı.");
    }

    // Yalnız müşteriyi ilgilendiren durumlar; diğerleri dükkanın iç işidir
    @TransactionalEventListener
    public void siparisDurumuDegisti(SiparisDurumuDegisti olay) {
        String haber = switch (olay.yeniDurum()) {
            case MONTAJ_BEKLIYOR -> "siparişiniz montaja hazır.";
            case DUKKANDAN_TESLIM_BEKLIYOR -> "siparişiniz hazır, dükkandan teslim alabilirsiniz.";
            case TESLIM_EDILDI -> "siparişiniz teslim edildi. Bizi tercih ettiğiniz için teşekkür ederiz.";
            default -> null;
        };
        if (haber != null) {
            gonder(olay.dukkanId(), olay.siparisId(), haber);
        }
    }

    // Ör. "Örnek Perde: Merhaba Ayşe Yılmaz, 12 numaralı siparişiniz alındı."
    private void gonder(Long dukkanId, Long siparisId, String haber) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(dukkanId, siparisId);
        String musteri = OlayMetinleri.kisi(siparis.getMusteri());
        olayYayinlayici.publishEvent(new BildirimMesaji(musteri, siparis.getMusteri().getTelegramSohbetId(),
                siparis.getDukkan().getAd() + ": Merhaba " + musteri + ", " + siparisId + " numaralı " + haber));
    }

}
