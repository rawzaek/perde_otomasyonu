package com.java.perde.bildirim.olay;

import com.java.perde.bildirim.service.SistemHareketiService;
import com.java.perde.odeme.enums.OdemeYontemi;
import com.java.perde.odeme.olay.IbanReddedildi;
import com.java.perde.odeme.olay.IbanTeyitBekliyor;
import com.java.perde.odeme.olay.OdemeAlindi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.olay.FabrikaIptaliBildirildi;
import com.java.perde.siparis.olay.MusteriFiyatiReddetti;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.olay.SiparisOlusturuldu;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uretim.olay.DikisTalebiGeriCekildi;
import com.java.perde.uretim.olay.DikisTalebiGonderildi;
import com.java.perde.uretim.olay.DikisTalebiKabulEdildi;
import com.java.perde.uretim.olay.DikisTalebiTamamlandi;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.olay.TerziDukkanaBaglandi;
import com.java.perde.uyelik.service.TerziDukkanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Aynı olayların ikinci gözlemcisi: "kim ne yaptı" kaydını tutar. BildirimDinleyici'den bağımsızdır;
 * her biri kendi işleminde çalıştığı için birinin hatası diğerini etkilemez.
 */
@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW) // Asıl işlem bitti; kayıt için yeni işlem açılır
public class SistemHareketiDinleyici {

    private final SistemHareketiService hareketService;
    private final SiparisService siparisService;
    private final TerziDukkanService terziDukkanService;

    @TransactionalEventListener
    public void siparisOlusturuldu(SiparisOlusturuldu olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), IslemiYapan.id(),
                olay.tadilat() ? "Tadilat siparişi açıldı" : "Sipariş açıldı");
    }

    @TransactionalEventListener
    public void siparisDurumuDegisti(SiparisDurumuDegisti olay) {
        String neden = olay.degistirenCalisanId() == null ? "Müşteri fiyatı Telegram'dan onayladı: " : "Sipariş durumu değişti: ";
        siparisHareketi(olay.dukkanId(), olay.siparisId(), olay.degistirenCalisanId(), neden
                + OlayMetinleri.durum(olay.eskiDurum()) + " → " + OlayMetinleri.durum(olay.yeniDurum()));
    }

    @TransactionalEventListener
    public void musteriFiyatiReddetti(MusteriFiyatiReddetti olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), null, "Müşteri fiyatı Telegram'dan onaylamadı");
    }

    @TransactionalEventListener
    public void fabrikaIptaliBildirildi(FabrikaIptaliBildirildi olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), IslemiYapan.id(),
                "Sipariş iptali fabrikaya bildirildi: " + olay.tedarikciAd());
    }

    @TransactionalEventListener
    public void dikisTalebiGonderildi(DikisTalebiGonderildi olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), IslemiYapan.id(),
                (olay.tadilat() ? "Tadilat" : "Dikiş") + " işi " + olay.terziIdler().size() + " terziye gönderildi");
    }

    @TransactionalEventListener
    public void dikisTalebiKabulEdildi(DikisTalebiKabulEdildi olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), olay.terziId(), "Terzi dikiş işini aldı");
    }

    @TransactionalEventListener
    public void dikisTalebiTamamlandi(DikisTalebiTamamlandi olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), olay.terziId(), "Terzi dikiş işini bitirdi");
    }

    @TransactionalEventListener
    public void dikisTalebiGeriCekildi(DikisTalebiGeriCekildi olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), IslemiYapan.id(),
                (olay.tadilat() ? "Tadilat" : "Dikiş") + " işi terzilerden geri çekildi");
    }

    @TransactionalEventListener
    public void odemeAlindi(OdemeAlindi olay) {
        // IBAN ödemesinde bu olay, patron paranın geldiğini teyit edince yayınlanır
        String islem = olay.yontem() == OdemeYontemi.IBAN ? " IBAN ödemesi teyit edildi" : " ödeme alındı";
        siparisHareketi(olay.dukkanId(), olay.siparisId(), IslemiYapan.id(), OlayMetinleri.tutar(olay.tutar()) + islem);
    }

    @TransactionalEventListener
    public void ibanTeyitBekliyor(IbanTeyitBekliyor olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), IslemiYapan.id(),
                OlayMetinleri.tutar(olay.tutar()) + " IBAN ödemesi girildi, teyit bekliyor");
    }

    @TransactionalEventListener
    public void ibanReddedildi(IbanReddedildi olay) {
        siparisHareketi(olay.dukkanId(), olay.siparisId(), IslemiYapan.id(),
                OlayMetinleri.tutar(olay.tutar()) + " IBAN ödemesi reddedildi");
    }

    @TransactionalEventListener
    public void terziDukkanaBaglandi(TerziDukkanaBaglandi olay) {
        Dukkan dukkan = terziDukkanService.terzininDukkaniniGetir(olay.terziId(), olay.dukkanId());
        hareketService.kaydet(dukkan, olay.terziId(), null, "Terzi dükkana bağlandı");
    }

    private void siparisHareketi(Long dukkanId, Long siparisId, Long yapanId, String aciklama) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(dukkanId, siparisId);
        hareketService.kaydet(siparis.getDukkan(), yapanId, siparis, aciklama);
    }

}
