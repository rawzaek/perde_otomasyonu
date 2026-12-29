package com.java.perde.bildirim.olay;

import com.java.perde.bildirim.service.BildirimService;
import com.java.perde.odeme.olay.IbanReddedildi;
import com.java.perde.odeme.olay.IbanTeyitBekliyor;
import com.java.perde.odeme.olay.OdemeAlindi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.olay.FabrikaIptaliBekliyor;
import com.java.perde.siparis.olay.FabrikaIptaliBildirildi;
import com.java.perde.siparis.olay.MusteriFiyatiReddetti;
import com.java.perde.siparis.olay.SahaIsiVerildi;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.olay.SiparisOlusturuldu;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uretim.olay.DikisTalebiGeriCekildi;
import com.java.perde.uretim.olay.DikisTalebiGonderildi;
import com.java.perde.uretim.olay.DikisTalebiKabulEdildi;
import com.java.perde.uretim.olay.DikisTalebiTamamlandi;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.olay.TerziDukkanaBaglandi;
import com.java.perde.uyelik.service.CalisanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer deseninde "gözlemci": olayları dinler, ilgili kişilere bildirim yazar. Olayı yayınlayan modüller
 * (sipariş, üretim, ödeme, üyelik) bu sınıfı bilmez.
 *
 * @TransactionalEventListener: asıl işlem kesinleştikten (commit) sonra çalışır. İşlem geri alınırsa bildirim yazılmaz,
 * bildirimde hata çıkarsa da asıl işlem bozulmaz.
 * REQUIRES_NEW: asıl işlem bittiği için bildirimler yeni bir işlemde kaydedilir; yoksa yazılanlar kaydedilmez.
 */
@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class BildirimDinleyici {

    private final BildirimService bildirimService;
    private final SiparisService siparisService;
    private final CalisanService calisanService;

    // Patronlara; siparişi açan patronsa ona gitmez
    @TransactionalEventListener
    public void siparisOlusturuldu(SiparisOlusturuldu olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        bildirimService.bildir(haric(calisanService.dukkaninPatronlari(olay.dukkanId()), IslemiYapan.id()), siparis,
                (olay.tadilat() ? "Yeni tadilat siparişi: " : "Yeni sipariş: ") + OlayMetinleri.siparis(siparis));
    }

    // Patronlara ve siparişin ölçüsünü alan çalışana; durumu değiştiren kişiye kendi yaptığı iş bildirilmez
    @TransactionalEventListener
    public void siparisDurumuDegisti(SiparisDurumuDegisti olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        String metin = OlayMetinleri.siparis(siparis) + ": " + OlayMetinleri.durum(olay.yeniDurum());
        if (olay.degistirenCalisanId() == null) { // Çalışan değil, müşteri değiştirdi
            metin = "Müşteri fiyatı Telegram'dan onayladı, " + metin;
        }
        bildirimService.bildir(haric(ilgililer(olay.dukkanId(), siparis), olay.degistirenCalisanId()), siparis, metin);
    }

    // Müşteriyle görüşülmesi gerektiği için patronlara ve siparişin ölçüsünü alan çalışana
    @TransactionalEventListener
    public void musteriFiyatiReddetti(MusteriFiyatiReddetti olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        bildirimService.bildir(ilgililer(olay.dukkanId(), siparis), siparis,
                "Müşteri fiyatı onaylamadı, arayın: " + OlayMetinleri.siparis(siparis));
    }

    // Ölçüye ya da montaja gönderilen kişiye; patron kendisini seçtiyse gitmez
    @TransactionalEventListener
    public void sahaIsiVerildi(SahaIsiVerildi olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        String randevu = olay.randevuZamani() == null
                ? "randevu henüz verilmedi" : "randevu " + OlayMetinleri.zaman(olay.randevuZamani());
        bildirimService.bildir(haric(List.of(calisanService.calisanGetir(olay.gidenId())), IslemiYapan.id()), siparis,
                "Size " + olay.tur().getAd() + " işi verildi: " + OlayMetinleri.siparis(siparis) + ", " + randevu);
    }

    // Yapılacak bir iş olduğu için siparişi kendisi iptal eden patrona da gider
    @TransactionalEventListener
    public void fabrikaIptaliBekliyor(FabrikaIptaliBekliyor olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        bildirimService.bildir(calisanService.dukkaninPatronlari(olay.dukkanId()), siparis,
                "Sipariş iptal edildi, fabrikaya bildirilmesi gerekiyor: " + OlayMetinleri.siparis(siparis));
    }

    // Patronlara; fabrikaya bildiren patronsa ona gitmez
    @TransactionalEventListener
    public void fabrikaIptaliBildirildi(FabrikaIptaliBildirildi olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        bildirimService.bildir(haric(calisanService.dukkaninPatronlari(olay.dukkanId()), IslemiYapan.id()), siparis,
                "Sipariş iptali fabrikaya bildirildi (" + olay.tedarikciAd() + "): " + OlayMetinleri.siparis(siparis));
    }

    // Talebin gönderildiği bütün terzilere
    @TransactionalEventListener
    public void dikisTalebiGonderildi(DikisTalebiGonderildi olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        // Terziye müşterinin adı yazılmaz, dükkanın adı yeterli
        bildirimService.bildir(terziler(olay.terziIdler()), siparis, siparis.getDukkan().getAd() + " size yeni bir "
                + (olay.tadilat() ? "tadilat" : "dikiş") + " işi gönderdi (" + siparis.getId() + " numaralı sipariş)");
    }

    @TransactionalEventListener
    public void dikisTalebiKabulEdildi(DikisTalebiKabulEdildi olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        Calisan terzi = calisanService.calisanGetir(olay.terziId());
        bildirimService.bildir(calisanService.dukkaninPatronlari(olay.dukkanId()), siparis,
                OlayMetinleri.kisi(terzi) + " dikiş işini aldı: " + OlayMetinleri.siparis(siparis));
    }

    @TransactionalEventListener
    public void dikisTalebiTamamlandi(DikisTalebiTamamlandi olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        Calisan terzi = calisanService.calisanGetir(olay.terziId());
        bildirimService.bildir(calisanService.dukkaninPatronlari(olay.dukkanId()), siparis,
                OlayMetinleri.kisi(terzi) + " dikiş işini bitirdi: " + OlayMetinleri.siparis(siparis));
    }

    // İş artık listelerinde görünmeyeceği için, talebin gitmiş olduğu bütün terzilere
    @TransactionalEventListener
    public void dikisTalebiGeriCekildi(DikisTalebiGeriCekildi olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        bildirimService.bildir(terziler(olay.terziIdler()), siparis, siparis.getDukkan().getAd() + " "
                + (olay.tadilat() ? "tadilat" : "dikiş") + " işini geri çekti (" + siparis.getId() + " numaralı sipariş)");
    }

    // Tutarı sadece patronlar görür; ödemeyi alan ya da teyit eden patrona kendi işlemi bildirilmez
    @TransactionalEventListener
    public void odemeAlindi(OdemeAlindi olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        bildirimService.bildir(haric(calisanService.dukkaninPatronlari(olay.dukkanId()), IslemiYapan.id()), siparis,
                OlayMetinleri.tutar(olay.tutar()) + " ödeme alındı: " + OlayMetinleri.siparis(siparis));
    }

    // Yapılacak bir iş olduğu için ödemeyi kendisi giren patrona da gider
    @TransactionalEventListener
    public void ibanTeyitBekliyor(IbanTeyitBekliyor olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        bildirimService.bildir(calisanService.dukkaninPatronlari(olay.dukkanId()), siparis,
                OlayMetinleri.tutar(olay.tutar()) + " IBAN ödemesi teyidinizi bekliyor: " + OlayMetinleri.siparis(siparis));
    }

    // Patronlara ve ödemeyi sisteme giren çalışana; reddeden kişiye kendi işlemi bildirilmez
    @TransactionalEventListener
    public void ibanReddedildi(IbanReddedildi olay) {
        Siparis siparis = siparisService.dukkaninSiparisiniGetir(olay.dukkanId(), olay.siparisId());
        List<Calisan> ilgililer = new ArrayList<>(calisanService.dukkaninPatronlari(olay.dukkanId()));
        ilgililer.add(calisanService.calisanGetir(olay.alanCalisanId()));
        bildirimService.bildir(haric(ilgililer, IslemiYapan.id()), siparis,
                OlayMetinleri.tutar(olay.tutar()) + " IBAN ödemesi reddedildi: " + OlayMetinleri.siparis(siparis));
    }

    @TransactionalEventListener
    public void terziDukkanaBaglandi(TerziDukkanaBaglandi olay) {
        Calisan terzi = calisanService.calisanGetir(olay.terziId());
        bildirimService.bildir(calisanService.dukkaninPatronlari(olay.dukkanId()), null,
                "Terzi " + OlayMetinleri.kisi(terzi) + " dükkanınıza bağlandı");
    }

    private List<Calisan> ilgililer(Long dukkanId, Siparis siparis) {
        List<Calisan> ilgililer = new ArrayList<>(calisanService.dukkaninPatronlari(dukkanId));
        if (siparis.getOlcuyuAlan() != null) {
            ilgililer.add(siparis.getOlcuyuAlan());
        }
        return ilgililer;
    }

    private List<Calisan> terziler(List<Long> terziIdler) {
        List<Calisan> terziler = new ArrayList<>();
        for (Long terziId : terziIdler) {
            terziler.add(calisanService.calisanGetir(terziId));
        }
        return terziler;
    }

    private static List<Calisan> haric(List<? extends Calisan> kisiler, Long haricId) {
        List<Calisan> kalanlar = new ArrayList<>();
        for (Calisan kisi : kisiler) {
            if (!kisi.getId().equals(haricId)) {
                kalanlar.add(kisi);
            }
        }
        return kalanlar;
    }

}
