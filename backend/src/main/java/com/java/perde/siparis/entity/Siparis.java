package com.java.perde.siparis.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.siparis.durum.SiparisDurumlari;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Musteri;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Müşterinin siparişi: bütün işin başlığı. Kalemleri (oda ve ürün satırları) SiparisKalemi tutar.
 * Dükkan, müşteri ve adres LAZY yüklenir: transaction içinde okunmalıdır.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Siparis extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "musteri_id", nullable = false)
    private Musteri musteri;

    // Müşterinin adreslerinden biri; sipariş hangi adrese ait olduğunu bilir
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "adres_id", nullable = false)
    private Adres adres;

    @Enumerated(EnumType.STRING) // Veritabanına sıra numarası değil adı yazılır (ör. TALEP_ALINDI)
    @Column(length = 30, nullable = false)
    private SiparisDurumKodu durum = SiparisDurumKodu.TALEP_ALINDI; // Yeni sipariş hep bu durumla başlar

    // Tahmini ölçüyle hesaplanan ücret; ölçü gelmeden önce boş olabilir
    @Column(precision = 12, scale = 2) // Para: numeric(12,2), Java'da BigDecimal
    private BigDecimal tahminiUcret;

    /**
     * State deseninde "Context" rolü: sipariş, ilerletme işini kendi durum nesnesine devreder.
     * Hangi durumun geleceğine durum sınıfı karar verir; son durumdaysa IsKuraliException (400) fırlar
     * ve durum değişmez. Yeni durumun kodu alana yazılır, kaydetmeyi işlem sonunda Hibernate yapar.
     */
    public void durumuIlerlet() {
        this.durum = SiparisDurumlari.kodundan(this.durum).sonraki().kod();
    }

}
