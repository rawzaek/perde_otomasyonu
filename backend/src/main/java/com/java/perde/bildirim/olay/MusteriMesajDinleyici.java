package com.java.perde.bildirim.olay;

import com.java.perde.bildirim.mesaj.BildirimMesaji;
import com.java.perde.bildirim.mesaj.FiyatCevabi;
import com.java.perde.odeme.olay.OdemeAlindi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.olay.OnaydakiFiyatDegisti;
import com.java.perde.siparis.olay.RandevuVerildi;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.olay.SiparisOlusturuldu;
import com.java.perde.siparis.service.SiparisService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.util.List;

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
        if (olay.tadilat()) { // Tadilat doğrudan Onay bekliyor'la başlar, durum değişikliği olayı çıkmaz
            fiyatSor(olay.dukkanId(), olay.siparisId(), "tadilat siparişiniz alındı. Fiyatı ");
        } else {
            gonder(olay.dukkanId(), olay.siparisId(), "siparişiniz alındı.");
        }
    }

    // Yalnız müşteriyi ilgilendiren durumlar; diğerleri dükkanın iç işidir
    @TransactionalEventListener
    public void siparisDurumuDegisti(SiparisDurumuDegisti olay) {
        if (olay.yeniDurum() == SiparisDurumKodu.ONAY_BEKLIYOR) {
            fiyatSor(olay.dukkanId(), olay.siparisId(), "siparişinizin fiyatı ");
            return;
        }
        String haber = switch (olay.yeniDurum()) {
            case MONTAJ_BEKLIYOR -> "siparişiniz montaja hazır.";
            case DUKKANDAN_TESLIM_BEKLIYOR -> "siparişiniz hazır, dükkandan teslim alabilirsiniz.";
            case TESLIM_EDILDI -> "siparişiniz teslim edildi. Bizi tercih ettiğiniz için teşekkür ederiz.";
            case IPTAL_EDILDI -> "siparişiniz iptal edildi. Sorunuz varsa dükkanımızı arayabilirsiniz.";
            default -> null;
        };
        if (haber != null) {
            gonder(olay.dukkanId(), olay.siparisId(), haber);
        }
    }

    // Eski mesajdaki butonlar artık geçmez, müşteri yeni mesajdan cevap verir
    @TransactionalEventListener
    public void onaydakiFiyatDegisti(OnaydakiFiyatDegisti olay) {
        fiyatSor(olay.dukkanId(), olay.siparisId(), "siparişinizin fiyatı değişti. Yeni fiyat ");
    }

    // Ölçüye ya da montaja ne zaman gidileceği; randevu değişince yeniden yazılır
    @TransactionalEventListener
    public void randevuVerildi(RandevuVerildi olay) {
        String randevu = "siparişinizin " + olay.tur().getAd() + " randevusu ";
        gonder(olay.dukkanId(), olay.siparisId(), randevu + (olay.degisti() ? "değişti. Yeni randevu: " : "verildi: ")
                + OlayMetinleri.zaman(olay.zaman()) + ".");
    }

    // IBAN ödemesinde patron teyit edince gelir; teyit bekleyen ödeme müşteriye "alındı" diye yazılmaz
    @TransactionalEventListener
    public void odemeAlindi(OdemeAlindi olay) {
        gonder(olay.dukkanId(), olay.siparisId(),
                "siparişiniz için " + OlayMetinleri.tutar(olay.tutar()) + " ödemeniz alındı. Teşekkür ederiz.");
    }

    // Ör. "Örnek Perde: Merhaba Ayşe Yılmaz, 12 numaralı siparişiniz alındı."
    private void gonder(Long dukkanId, Long siparisId, String haber) {
        gonder(siparisService.dukkaninSiparisiniGetir(dukkanId, siparisId), siparisId, haber, List.of());
    }

    // Fiyatı yazar, altına "Onaylıyorum" ve "Onaylamıyorum" butonlarını koyar. Cevap TelegramBaglantiDinleyici'ye gelir.
    private void fiyatSor(Long dukkanId, Long siparisId, String haber) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(dukkanId, siparisId);
        BigDecimal fiyat = siparis.getTahminiUcret();
        gonder(siparis, siparisId, haber + OlayMetinleri.tutar(fiyat) + ". Onaylıyor musunuz?",
                FiyatCevabi.butonlar(dukkanId, siparisId, fiyat));
    }

    private void gonder(Siparis siparis, Long siparisId, String haber, List<BildirimMesaji.Buton> butonlar) {
        String musteri = OlayMetinleri.kisi(siparis.getMusteri());
        olayYayinlayici.publishEvent(new BildirimMesaji(musteri, siparis.getMusteri().getTelegramSohbetId(),
                siparis.getDukkan().getAd() + ": Merhaba " + musteri + ", " + siparisId + " numaralı " + haber, butonlar));
    }

}
