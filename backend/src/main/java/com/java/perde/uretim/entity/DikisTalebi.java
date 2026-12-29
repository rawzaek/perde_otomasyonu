package com.java.perde.uretim.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uretim.durum.DikisTalebiDurumlari;
import com.java.perde.uretim.durum.DikisTalebiDurumu;
import com.java.perde.uretim.enums.DikisTalebiDurumKodu;
import com.java.perde.uyelik.entity.Terzi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Siparişin kumaşlı ürünlerinin dikişi için terzilere gönderilen talep. Aynı anda seçilen bütün terzilere gider,
 * ilk kabul eden alır. State deseninde "Context" rolü: işlemi yapıp yapamayacağını durum nesnesine sorar.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class DikisTalebi extends BaseEntity {

    // İyimser kilit: iki terzi aynı anda kabul ederse Hibernate ikincisinin eski sürümle yazmasına izin vermez
    @Version
    private Long surum;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siparis_id", nullable = false)
    private Siparis siparis;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private DikisTalebiDurumKodu durum = DikisTalebiDurumKodu.BEKLIYOR;

    // Talebin gönderildiği terziler
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "dikis_talebi_terzi",
            joinColumns = @JoinColumn(name = "dikis_talebi_id"),
            inverseJoinColumns = @JoinColumn(name = "terzi_id"))
    private Set<Terzi> terziler = new HashSet<>();

    @Column(precision = 8, scale = 2, nullable = false)
    private BigDecimal kumasMetresi; // Kumaşlı kalemlerin toplam kumaşı

    // Aşağıdakiler kabul edilince dolar. Ücret o anda sabitlenir: terzi fiyatını sonra değiştirse de aynı kalır.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kabul_eden_id")
    private Terzi kabulEden;

    @Column(precision = 12, scale = 2)
    private BigDecimal birimFiyat;

    @Column(precision = 12, scale = 2)
    private BigDecimal ucret;

    @Column
    private Instant kabulZamani;

    @Column
    private Instant tamamlanmaZamani;

    public void kabulEt(Terzi terzi, BigDecimal dikisFiyati) {
        durumaGec(durumNesnesi().kabulEt());
        this.kabulEden = terzi;
        this.birimFiyat = dikisFiyati;
        this.ucret = ucretHesapla(dikisFiyati);
        this.kabulZamani = Instant.now();
    }

    public void tamamla() {
        durumaGec(durumNesnesi().tamamla());
        this.tamamlanmaZamani = Instant.now();
    }

    public void geriCek() {
        durumaGec(durumNesnesi().geriCek());
    }

    public void siparisIptalEdildi() {
        durumaGec(durumNesnesi().siparisIptalEdildi());
    }

    // Ücret = metre başı dikiş fiyatı x toplam kumaş metresi, kuruşa yuvarlanmış
    public BigDecimal ucretHesapla(BigDecimal dikisFiyati) {
        return dikisFiyati.multiply(kumasMetresi).setScale(2, RoundingMode.HALF_UP);
    }

    private DikisTalebiDurumu durumNesnesi() {
        return DikisTalebiDurumlari.kodundan(durum);
    }

    private void durumaGec(DikisTalebiDurumu yeni) {
        this.durum = yeni.kod();
    }

}
