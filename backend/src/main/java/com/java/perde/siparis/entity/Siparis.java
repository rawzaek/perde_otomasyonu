package com.java.perde.siparis.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.durum.SiparisDurumlari;
import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TeslimSekli;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.enums.Yetki;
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
import org.hibernate.annotations.ColumnDefault;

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

    // Tadilat siparişi mi? Sadece müşterinin kendi perdesine yapılacak işlemleri içerir, yeni ürün içermez.
    @ColumnDefault("false") // Var olan siparişler bu sütun eklenirken "tadilat değil" sayılır
    @Column(nullable = false)
    private boolean tadilat = false;

    // Tahmini ölçüyle hesaplanan ücret; ölçü gelmeden önce boş olabilir
    @Column(precision = 12, scale = 2) // Para: numeric(12,2), Java'da BigDecimal
    private BigDecimal tahminiUcret;
    // Not: evde ölçü girilince bu alan ölçü sonrası fiyatla üstüne yazılır (karar, 12 Aralık); ad değiştirilmedi.

    // Siparişin ölçüsünü giren çalışan ("işi alan"); ölçü girilene kadar boştur. Sonraki düzenlemeleri o ve patron yapar.
    // Ölçüye kimin gideceği önceden belliyse SahaIsi'nde yazar; o zaman ölçüyü o kişi girer.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "olcuyu_alan_id")
    private Calisan olcuyuAlan;

    @Column(length = 500)
    private String iptalGerekcesi; // Sadece iptal edilmiş siparişte dolu

    /**
     * State deseninde "Context" rolü: sipariş, ilerletme işini kendi durum nesnesine devreder.
     * Hangi durumun geleceğine durum sınıfı karar verir; son durumdaysa IsKuraliException (400) fırlar
     * ve durum değişmez. Yeni durumun kodu alana yazılır, kaydetmeyi işlem sonunda Hibernate yapar.
     */
    public void durumuIlerlet(TeslimSekli teslimSekli) {
        this.durum = SiparisDurumlari.kodundan(this.durum).sonraki(teslimSekli).kod();
    }

    // İptal, sıradaki adım değil; biten (teslim/iptal) sipariş dışında her durumdan yapılabilir.
    public void iptalEt(String gerekce) {
        if (bittiMi()) {
            throw new IsKuraliException("Bu durumdaki sipariş iptal edilemez: " + this.durum);
        }
        this.durum = SiparisDurumKodu.IPTAL_EDILDI;
        this.iptalGerekcesi = gerekce;
    }

    public boolean bittiMi() {
        return SiparisDurumlari.kodundan(this.durum).bittiMi();
    }

    // Ölçü girilebilir mi sorusu da durum nesnesine sorulur (State): kural siparişte değil, durum sınıfında.
    public boolean olcuDegistirilebilir() {
        return SiparisDurumlari.kodundan(this.durum).olcuDegistirilebilir();
    }

    public boolean kalemDegistirilebilir() {
        return SiparisDurumlari.kodundan(this.durum).kalemDegistirilebilir();
    }

    // Şu anki durumdan ilerletmek için elemanın sahip olması gereken yetki (son durumda null)
    public Yetki ilerletmeYetkisi() {
        return SiparisDurumlari.kodundan(this.durum).ilerletmeYetkisi();
    }

    // Şu an müşterinin evinde yapılacak iş (ölçü ya da montaj); yoksa null
    public SahaIsiTuru sahaIsiTuru() {
        return SiparisDurumlari.kodundan(this.durum).sahaIsiTuru();
    }

    public boolean ilerlemekIcinOlcuGerekir() {
        return SiparisDurumlari.kodundan(this.durum).ilerlemekIcinOlcuGerekir();
    }

}
