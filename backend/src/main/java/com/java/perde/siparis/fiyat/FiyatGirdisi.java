package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.katalog.enums.KarBirimi;
import com.java.perde.katalog.enums.StorTuru;

import java.math.BigDecimal;
import java.util.List;

/**
 * Bir kalemin fiyatını hesaplamak için gereken her şey. Katalogdan ve kâr kuralından okunan değerler
 * dışarıda (sipariş oluştururken) toplanıp buraya konur; hesaplayıcılar veritabanına dokunmaz.
 * Kullanılmayan alanlar boş bırakılır (ör. kornişte dikiş ve stor türü yoktur).
 */
public final class FiyatGirdisi {

    private final List<OlcuGirdisi> olculer;       // Kalemin bütün camları
    private final BigDecimal malzemeAlisFiyati;    // Kumaş: metre başı; stor/jaluzi: m² başı; korniş: metre başı
    private final BigDecimal dikisBirimFiyati;     // Dahili fiyat listesindeki dikiş birim fiyatı (sadece kumaşlı)
    private final HesapBirimi dikisHesapBirimi;    // Dikişin neyle çarpılacağı: sadece METRE kabul edilir (sadece kumaşlı)
    private final KarBirimi karBirimi;             // Kâr kuralının birimi: METRE ya da METREKARE
    private final BigDecimal karBirimTutari;       // Kâr kuralındaki birim başına kâr
    private final StorTuru storTuru;               // Sadece storda dolu; zebra katsayısı buradan gelir

    public FiyatGirdisi(List<OlcuGirdisi> olculer,
                        BigDecimal malzemeAlisFiyati,
                        BigDecimal dikisBirimFiyati,
                        HesapBirimi dikisHesapBirimi,
                        KarBirimi karBirimi,
                        BigDecimal karBirimTutari,
                        StorTuru storTuru) {
        this.olculer = olculer == null ? null : List.copyOf(olculer); // Dışarıdan değiştirilemesin diye kopyalanır
        this.malzemeAlisFiyati = malzemeAlisFiyati;
        this.dikisBirimFiyati = dikisBirimFiyati;
        this.dikisHesapBirimi = dikisHesapBirimi;
        this.karBirimi = karBirimi;
        this.karBirimTutari = karBirimTutari;
        this.storTuru = storTuru;
    }

    public List<OlcuGirdisi> getOlculer() {
        return olculer;
    }

    public BigDecimal getMalzemeAlisFiyati() {
        return malzemeAlisFiyati;
    }

    public BigDecimal getDikisBirimFiyati() {
        return dikisBirimFiyati;
    }

    public HesapBirimi getDikisHesapBirimi() {
        return dikisHesapBirimi;
    }

    public KarBirimi getKarBirimi() {
        return karBirimi;
    }

    public BigDecimal getKarBirimTutari() {
        return karBirimTutari;
    }

    public StorTuru getStorTuru() {
        return storTuru;
    }

}
