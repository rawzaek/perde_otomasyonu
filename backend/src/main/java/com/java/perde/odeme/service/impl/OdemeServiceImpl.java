package com.java.perde.odeme.service.impl;

import com.java.perde.odeme.dto.request.OdemeAlRequest;
import com.java.perde.odeme.dto.request.TaksitTahsilatRequest;
import com.java.perde.odeme.dto.response.OdemeOzetiResponse;
import com.java.perde.odeme.dto.response.OdemeResponse;
import com.java.perde.odeme.dto.response.TeyitBekleyenResponse;
import com.java.perde.odeme.entity.Odeme;
import com.java.perde.odeme.entity.Taksit;
import com.java.perde.odeme.entity.TaksitPlani;
import com.java.perde.odeme.enums.OdemeDurumu;
import com.java.perde.odeme.enums.OdemeTuru;
import com.java.perde.odeme.enums.OdemeYontemi;
import com.java.perde.odeme.enums.TaksitDurumu;
import com.java.perde.odeme.mapper.OdemeMapper;
import com.java.perde.odeme.olay.IbanReddedildi;
import com.java.perde.odeme.olay.IbanTeyitBekliyor;
import com.java.perde.odeme.olay.OdemeAlindi;
import com.java.perde.odeme.repository.OdemeRepository;
import com.java.perde.odeme.repository.TaksitPlaniRepository;
import com.java.perde.odeme.repository.TaksitRepository;
import com.java.perde.odeme.service.OdemeService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.ortak.zaman.Tarih;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.service.CalisanService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Ödeme iş mantığı. Para değiştiren her metot önce sipariş satırını kilitler,
 * sonra kalan tutarı hesaplar; aynı siparişe aynı anda gelen istekler sırayla işlenir.
 */
@Service
@RequiredArgsConstructor
public class OdemeServiceImpl implements OdemeService {

    private final OdemeRepository odemeRepository;
    private final TaksitPlaniRepository taksitPlaniRepository;
    private final TaksitRepository taksitRepository;
    private final OdemeMapper odemeMapper;
    private final ApplicationEventPublisher olayYayinlayici; // Spring'in olay (event) göndericisi

    // Diğer modüllerin servisleri
    private final SiparisService siparisService;
    private final CalisanService calisanService;

    @Override
    @Transactional(readOnly = true)
    public OdemeOzetiResponse ozet(Long dukkanId, Long siparisId) {
        return ozetHazirla(siparisService.dukkaninSiparisiniGetir(dukkanId, siparisId));
    }

    @Override
    @Transactional
    public OdemeOzetiResponse odemeAl(Long dukkanId, Long calisanId, boolean sadeceKapora,
                                      Long siparisId, OdemeAlRequest istek) {
        if (istek.tur() == OdemeTuru.TAKSIT) {
            throw new IsKuraliException("Taksit, taksit tahsilatından alınır");
        }
        if (sadeceKapora && istek.tur() != OdemeTuru.KAPORA) {
            throw new AccessDeniedException("Kapora dışında ödeme almak için ODEME_ALMA yetkisi gerekli"); // 403
        }
        Siparis siparis = siparisiKilitle(dukkanId, siparisId);
        if (siparis.getTahminiUcret() == null) {
            throw new IsKuraliException("Siparişin fiyatı henüz belli değil, önce ölçü girilmeli");
        }

        Optional<TaksitPlani> plan = taksitPlaniRepository.findBySiparisId(siparisId);
        if (plan.isPresent() && odenmemisTaksitVar(plan.get())) {
            throw new IsKuraliException("Bu sipariş taksitlendirildi, ödeme taksitlerden alınmalı");
        }

        // Teyit bekleyen IBAN ödemesi de düşülür: o para gelince toplam, borcu aşmasın
        BigDecimal alinabilir = toplamBorc(siparis, plan).subtract(odenen(siparisId)).subtract(teyitBekleyen(siparisId));
        if (alinabilir.signum() <= 0) {
            throw new IsKuraliException("Bu siparişte alınacak ödeme kalmadı");
        }
        if (istek.tutar().compareTo(alinabilir) > 0) {
            throw new IsKuraliException("Tutar kalan borçtan fazla olamaz. En fazla: " + alinabilir + " TL");
        }

        kaydet(siparis, null, istek.tutar(), istek.yontem(), istek.tur(), calisanId, istek.aciklama());
        return ozetHazirla(siparis);
    }

    @Override
    @Transactional
    public OdemeOzetiResponse taksitTahsilEt(Long dukkanId, Long calisanId, Long taksitId, TaksitTahsilatRequest istek) {
        Long siparisId = taksitRepository.siparisIdBul(taksitId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Taksit bulunamadı"));
        Siparis siparis = siparisiKilitle(dukkanId, siparisId);
        // Kilitten sonra okunur: bu arada plan silinmiş ya da taksit ödenmiş olabilir
        Taksit taksit = taksitRepository.findById(taksitId)
                .orElseThrow(() -> new KayitBulunamadiException("Taksit bulunamadı"));
        if (taksit.getDurum() == TaksitDurumu.ODENDI) {
            throw new IsKuraliException("Bu taksit zaten ödenmiş");
        }
        if (taksit.getDurum() == TaksitDurumu.TEYIT_BEKLIYOR) {
            throw new IsKuraliException("Bu taksit için IBAN teyidi bekleniyor");
        }

        Odeme odeme = kaydet(siparis, taksit, taksit.getTutar(), istek.yontem(), OdemeTuru.TAKSIT, calisanId, istek.aciklama());
        taksit.setDurum(odeme.getDurum() == OdemeDurumu.ONAYLANDI ? TaksitDurumu.ODENDI : TaksitDurumu.TEYIT_BEKLIYOR);
        return ozetHazirla(siparis);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeyitBekleyenResponse> teyitBekleyenler(Long dukkanId) {
        return odemeRepository.findBySiparisDukkanIdAndDurumOrderById(dukkanId, OdemeDurumu.TEYIT_BEKLIYOR).stream()
                .map(odemeMapper::teyitBekleyenCevabi)
                .toList();
    }

    @Override
    @Transactional
    public OdemeResponse teyitEt(Long dukkanId, Long odemeId, boolean onay) {
        Long siparisId = odemeRepository.siparisIdBul(odemeId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Ödeme bulunamadı"));
        siparisiKilitle(dukkanId, siparisId);
        Odeme odeme = odemeRepository.findById(odemeId)
                .orElseThrow(() -> new KayitBulunamadiException("Ödeme bulunamadı"));
        if (odeme.getDurum() != OdemeDurumu.TEYIT_BEKLIYOR) {
            throw new IsKuraliException("Bu ödeme teyit beklemiyor");
        }

        Taksit taksit = odeme.getTaksit();
        if (onay) {
            odeme.setDurum(OdemeDurumu.ONAYLANDI);
            odeme.setTahsilTarihi(Tarih.bugun());
            if (taksit != null) {
                taksit.setDurum(TaksitDurumu.ODENDI);
            }
            odemeAlindiYayinla(dukkanId, odeme);
        } else {
            odeme.setDurum(OdemeDurumu.REDDEDILDI);
            if (taksit != null) {
                taksit.setDurum(TaksitDurumu.BEKLIYOR); // Para gelmedi: taksit yeniden ödenebilir
            }
            olayYayinlayici.publishEvent(new IbanReddedildi(
                    dukkanId, siparisId, odemeId, odeme.getTutar(), odeme.getAlanCalisan().getId()));
        }
        return odemeMapper.odemeCevabi(odeme);
    }

    // ------------------------------------------------------------------ Yardımcılar

    private Siparis siparisiKilitle(Long dukkanId, Long siparisId) {
        return odemeRepository.siparisiKilitle(siparisId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Sipariş bulunamadı"));
    }

    // Ödemeyi kaydeder ve olayını yayınlar. Nakit ve kart hemen onaylıdır, IBAN patronun teyidini bekler.
    private Odeme kaydet(Siparis siparis, Taksit taksit, BigDecimal tutar, OdemeYontemi yontem, OdemeTuru tur,
                         Long calisanId, String aciklama) {
        boolean teyitGerekir = yontem == OdemeYontemi.IBAN;
        Odeme odeme = new Odeme();
        odeme.setSiparis(siparis);
        odeme.setTaksit(taksit);
        odeme.setTutar(tutar);
        odeme.setYontem(yontem);
        odeme.setTur(tur);
        odeme.setAlanCalisan(calisanService.calisanGetir(calisanId));
        odeme.setAciklama(aciklama == null || aciklama.isBlank() ? null : aciklama.trim());
        odeme.setDurum(teyitGerekir ? OdemeDurumu.TEYIT_BEKLIYOR : OdemeDurumu.ONAYLANDI);
        odeme.setTahsilTarihi(teyitGerekir ? null : Tarih.bugun());
        odemeRepository.save(odeme); // Olayda ödemenin id'si gerektiği için önce kaydedilir

        Long dukkanId = siparis.getDukkan().getId();
        if (teyitGerekir) {
            olayYayinlayici.publishEvent(new IbanTeyitBekliyor(dukkanId, siparis.getId(), odeme.getId(), tutar));
        } else {
            odemeAlindiYayinla(dukkanId, odeme);
        }
        return odeme;
    }

    private void odemeAlindiYayinla(Long dukkanId, Odeme odeme) {
        olayYayinlayici.publishEvent(new OdemeAlindi(
                dukkanId, odeme.getSiparis().getId(), odeme.getId(), odeme.getTutar(), odeme.getYontem()));
    }

    private boolean odenmemisTaksitVar(TaksitPlani plan) {
        return taksitRepository.findByPlanIdOrderByTaksitNo(plan.getId()).stream()
                .anyMatch(t -> t.getDurum() != TaksitDurumu.ODENDI);
    }

    private BigDecimal odenen(Long siparisId) {
        return odemeRepository.toplam(siparisId, OdemeDurumu.ONAYLANDI);
    }

    private BigDecimal teyitBekleyen(Long siparisId) {
        return odemeRepository.toplam(siparisId, OdemeDurumu.TEYIT_BEKLIYOR);
    }

    // Sipariş ücreti + (varsa) taksit planının vade farkı
    private static BigDecimal toplamBorc(Siparis siparis, Optional<TaksitPlani> plan) {
        return siparis.getTahminiUcret().add(plan.map(TaksitPlani::getVadeFarki).orElse(BigDecimal.ZERO));
    }

    private OdemeOzetiResponse ozetHazirla(Siparis siparis) {
        Long siparisId = siparis.getId();
        Dukkan dukkan = siparis.getDukkan();
        Optional<TaksitPlani> plan = taksitPlaniRepository.findBySiparisId(siparisId);
        BigDecimal ucret = siparis.getTahminiUcret(); // Ölçü girilene kadar null
        BigDecimal toplamBorc = ucret == null ? null : toplamBorc(siparis, plan);
        BigDecimal odenen = odenen(siparisId);
        BigDecimal teyitBekleyen = teyitBekleyen(siparisId);
        BigDecimal kalan = toplamBorc == null ? null : toplamBorc.subtract(odenen);
        boolean taksitlendirilebilir = plan.isEmpty() && kalan != null && kalan.signum() > 0
                && teyitBekleyen.signum() == 0 && !siparis.kalemDegistirilebilir();

        return new OdemeOzetiResponse(
                siparisId,
                ucret,
                plan.map(TaksitPlani::getVadeFarki).orElse(BigDecimal.ZERO),
                toplamBorc,
                odenen,
                teyitBekleyen,
                kalan,
                dukkan.getKaporaOrani(),
                ucret == null ? null : TaksitHesaplayici.yuzde(ucret, dukkan.getKaporaOrani()),
                taksitlendirilebilir,
                dukkan.getIban(),
                dukkan.getIbanSahibi(),
                odemeRepository.findBySiparisIdOrderById(siparisId).stream().map(odemeMapper::odemeCevabi).toList(),
                plan.map(p -> odemeMapper.planCevabi(p, taksitRepository.findByPlanIdOrderByTaksitNo(p.getId()), ucret))
                        .orElse(null)
        );
    }

}
