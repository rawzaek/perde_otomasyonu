package com.java.perde.siparis.tadilat;

import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.entity.TadilatIslemi;
import com.java.perde.siparis.entity.TadilatKalemi;
import com.java.perde.siparis.enums.TadilatIslemTuru;
import com.java.perde.siparis.enums.TadilatPerdeTuru;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Builder deseni: tadilat kalemini adım adım kurar. İşlemler tek tek eklenir ve her adımda kurallar kontrol edilir;
 * olustur() çağrılmadan ortaya kalem çıkmaz, bu yüzden kurala uymayan ya da yarım bir kalem kaydedilemez.
 * <pre>
 * new TadilatKalemiBuilder(TadilatPerdeTuru.KUMAS)
 *         .siparis(siparis, tadilatTuru).oda("Salon")
 *         .islem(BOY_KISALTMA, 2, yeniBoy).islem(EKSIK_DUGME, 5, null)
 *         .olustur(fiyatlar);
 * </pre>
 */
public class TadilatKalemiBuilder {

    private final TadilatPerdeTuru perdeTuru;
    private final List<TadilatIslemi> islemler = new ArrayList<>();
    private Siparis siparis;
    private UrunTuru urunTuru;
    private String odaAdi;
    private String aciklama;

    // Perdenin türü baştan bilinmeli: hangi işlemin eklenebileceği ona bağlı
    public TadilatKalemiBuilder(TadilatPerdeTuru perdeTuru) {
        this.perdeTuru = perdeTuru;
    }

    public TadilatKalemiBuilder siparis(Siparis siparis, UrunTuru tadilatTuru) {
        this.siparis = siparis;
        this.urunTuru = tadilatTuru;
        return this; // Kendini döner ki çağrılar zincir halinde yazılabilsin
    }

    public TadilatKalemiBuilder oda(String odaAdi) {
        this.odaAdi = odaAdi == null ? null : odaAdi.trim();
        return this;
    }

    public TadilatKalemiBuilder aciklama(String aciklama) {
        this.aciklama = aciklama == null || aciklama.isBlank() ? null : aciklama.trim();
        return this;
    }

    // yeniOlcu: kısaltmada zorunlu (cm), diğer işlemlerde boş olmalı
    public TadilatKalemiBuilder islem(TadilatIslemTuru tur, int adet, BigDecimal yeniOlcu) {
        if (!perdeTuru.getIslemler().contains(tur)) {
            throw new IsKuraliException(perdeTuru.getAd() + " için \"" + tur.getAd() + "\" yapılamaz");
        }
        if (eklendi(tur)) {
            throw new IsKuraliException("\"" + tur.getAd() + "\" aynı perdede iki kez seçilemez");
        }
        TadilatIslemTuru yasak = tur.birlikteSecilemeyen();
        if (yasak != null && eklendi(yasak)) {
            throw new IsKuraliException("\"" + yasak.getAd() + "\" ile \"" + tur.getAd() + "\" birlikte seçilemez");
        }
        if (adet < 1) {
            throw new IsKuraliException("\"" + tur.getAd() + "\" adedi en az 1 olmalı");
        }
        if (tur.isOlcuGerekir() && (yeniOlcu == null || yeniOlcu.signum() <= 0)) {
            throw new IsKuraliException("\"" + tur.getAd() + "\" için yeni ölçü girilmeli");
        }
        if (!tur.isOlcuGerekir() && yeniOlcu != null) {
            throw new IsKuraliException("\"" + tur.getAd() + "\" için ölçü girilmez");
        }
        TadilatIslemi islem = new TadilatIslemi();
        islem.setTur(tur);
        islem.setAdet(adet);
        islem.setYeniOlcu(yeniOlcu);
        islemler.add(islem);
        return this;
    }

    // Son adım: kalem kurulur ve fiyatı hesaplanır. birimFiyat, işlemin birim fiyatını verir (yoksa kendisi hata fırlatır).
    public TadilatKalemi olustur(Function<TadilatIslemTuru, BigDecimal> birimFiyat) {
        if (siparis == null || urunTuru == null) {
            throw new IllegalStateException("Tadilat kaleminin siparişi verilmedi"); // Kullanıcının değil kodun hatası
        }
        if (odaAdi == null || odaAdi.isEmpty()) {
            throw new IsKuraliException("Tadilat yapılacak perdenin odası yazılmalı");
        }
        if (islemler.isEmpty()) {
            throw new IsKuraliException("En az bir tadilat işlemi seçilmeli");
        }
        TadilatKalemi kalem = new TadilatKalemi();
        kalem.setSiparis(siparis);
        kalem.setUrunTuru(urunTuru);
        kalem.setOdaAdi(odaAdi);
        kalem.setPerdeTuru(perdeTuru);
        kalem.setAciklama(aciklama);

        BigDecimal toplam = BigDecimal.ZERO;
        for (TadilatIslemi islem : islemler) {
            islem.setBirimFiyat(birimFiyat.apply(islem.getTur()));
            islem.setTutar(islem.getBirimFiyat().multiply(BigDecimal.valueOf(islem.getAdet()))
                    .setScale(2, RoundingMode.HALF_UP));
            islem.setKalem(kalem);
            kalem.getIslemler().add(islem);
            toplam = toplam.add(islem.getTutar());
        }
        // Malzeme satılmaz, kâr ayrıca eklenmez (karar, 28 Aralık): listedeki fiyat müşteriye söylenen fiyattır
        kalem.setAlisFiyati(BigDecimal.ZERO);
        kalem.setIscilikUcreti(toplam);
        kalem.setKarTutari(BigDecimal.ZERO);
        kalem.setSatisFiyati(toplam);
        return kalem;
    }

    private boolean eklendi(TadilatIslemTuru tur) {
        return islemler.stream().anyMatch(i -> i.getTur() == tur);
    }

}
