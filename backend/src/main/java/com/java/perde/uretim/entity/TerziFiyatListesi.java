package com.java.perde.uretim.entity;

import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.ortak.Kopyalanabilir;
import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Terzi;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Terzinin iş fiyatları. Dükkanı boş olan liste terzinin ana listesidir; terzi bir dükkana bağlanınca
 * ana liste o dükkan için kopyalanır (Prototype). Kopya bağımsızdır: birindeki fiyat değişikliği diğerini etkilemez.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"terzi_id", "dukkan_id"}))
@Getter
@Setter
@NoArgsConstructor
public class TerziFiyatListesi extends BaseEntity implements Kopyalanabilir<TerziFiyatListesi> {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terzi_id", nullable = false)
    private Terzi terzi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dukkan_id") // Boşsa (null) ana liste
    private Dukkan dukkan;

    @OneToMany(mappedBy = "liste", cascade = CascadeType.PERSIST) // Liste kaydedilince içindeki yeni kalemler de kaydedilir
    @OrderBy("ad")
    private List<TerziFiyatKalemi> kalemler = new ArrayList<>();

    /** Kalemleriyle birlikte (derin) kopya. Dükkan kopyalanmaz: kopyanın kime ait olacağını çağıran belirler. */
    @Override
    public TerziFiyatListesi kopyala() {
        TerziFiyatListesi kopya = new TerziFiyatListesi();
        kopya.terzi = terzi;
        kalemler.forEach(k -> kopya.kalemEkle(k.kopyala()));
        return kopya;
    }

    /**
     * Verilen addaki işin birim fiyatı; girilmemişse boş. metreBasi: birimin metre olması mı (dikiş),
     * olmaması mı (adetle çarpılan tadilat işleri) beklendiği. Birimi uymayan fiyat yanlış ücret vereceği için sayılmaz.
     */
    public Optional<BigDecimal> isFiyati(String ad, boolean metreBasi) {
        return kalemler.stream()
                .filter(k -> k.getAd().equalsIgnoreCase(ad) && (k.getHesapBirimi() == HesapBirimi.METRE) == metreBasi)
                .map(TerziFiyatKalemi::getBirimFiyat)
                .findFirst();
    }

    /** Verilen listedeki, burada aynı adla bulunmayan kalemlerin kopyasını ekler; var olan fiyatlara dokunmaz. */
    public void eksikleriEkle(TerziFiyatListesi kaynak) {
        for (TerziFiyatKalemi kalem : kaynak.kalemler) {
            if (kalemler.stream().noneMatch(k -> k.getAd().equals(kalem.getAd()))) {
                kalemEkle(kalem.kopyala());
            }
        }
    }

    // İlişkinin iki tarafını birlikte kurar
    private void kalemEkle(TerziFiyatKalemi kalem) {
        kalem.setListe(this);
        kalemler.add(kalem);
    }

}
