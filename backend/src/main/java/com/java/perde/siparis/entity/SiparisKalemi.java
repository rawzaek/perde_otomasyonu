package com.java.perde.siparis.entity;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.ortak.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Siparişin bir satırı: "şu odadaki şu ürün" (ör. Salon / Tül). Soyut sınıf; ürün ailesine göre alt sınıfları var:
 * KumasliKalem, MekanizmaliKalem, KornisKalemi, TadilatKalemi.
 * JOINED: her sınıf kendi tablosuna yazılır. Sonradan değiştirilirse tablolar elle düzeltilmelidir.
 * Fiyatlar sipariş anında buraya kopyalanır; katalog fiyatı sonradan değişse de siparişin fiyatı değişmez.
 * Fiyat alanları hesaplanana kadar boştur. Siparis ve ürün türü LAZY yüklenir.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
public abstract class SiparisKalemi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siparis_id", nullable = false) // Siparişsiz kalem eklenemez
    private Siparis siparis;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "urun_turu_id", nullable = false)
    private UrunTuru urunTuru;

    @Column(length = 100, nullable = false)
    private String odaAdi; // Salon, yatak odası vb.

    @Column(precision = 12, scale = 2)
    private BigDecimal alisFiyati; // Katalogdaki malzeme (kumaş/model) alış fiyatından kopyalanan tutar

    @Column(precision = 12, scale = 2)
    private BigDecimal iscilikUcreti; // Dikiş/dahili fiyat listesinden kopyalanan tutar

    @Column(precision = 12, scale = 2)
    private BigDecimal karTutari;

    @Column(precision = 12, scale = 2)
    private BigDecimal satisFiyati; // Müşteriye söylenen kalem fiyatı

    @Column
    private Instant fabrikaSiparisZamani; // Tedarikçiye sipariş verildiği an; verilmediyse boş. Bilgi içindir, siparişi durdurmaz

    // Fabrikaya verilmiş ürünün siparişi iptal edilince true olur; dükkan iptali fabrikaya bildirince yine false olur
    @ColumnDefault("false") // Var olan kalemler bu sütun eklenirken bildirilecek iptali yok sayılır
    @Column(nullable = false)
    private boolean fabrikaIptaliBekliyor;

    // Kalemin seçilen katalog kaydı (kumaş, stor/jaluzi modeli ya da korniş modeli); alış fiyatı ve adı buradan okunur.
    // Tadilatta katalog kaydı yoktur, null döner.
    // Soyut: her alt sınıf kendi alanını döner. Adı "get" ile başlamaz, veritabanı alanı sanılmasın.
    public abstract KatalogKalemi katalogKalemi();

}
