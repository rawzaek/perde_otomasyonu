package com.java.perde.uyelik.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.enums.DavetDurumu;
import com.java.perde.uyelik.enums.DavetTuru;
import com.java.perde.uyelik.enums.Yetki;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Patronun ürettiği tek kullanımlık, süreli davet kodu. Eleman kodlarında yetkiler de koda yazılır;
 * kişi kodla katılınca bunlar Eleman'a kopyalanır. Dükkan ve yetkiler LAZY yüklenir.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class DavetKodu extends BaseEntity {

    @Column(length = 20, nullable = false, unique = true)
    private String kod;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private DavetTuru tur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @Column(nullable = false)
    private Instant gecerlilikBitisi;

    @Column(nullable = false)
    private boolean kullanildi = false;

    @Column(nullable = false)
    private boolean iptalEdildi = false;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "davet_kodu_yetki", joinColumns = @JoinColumn(name = "davet_kodu_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "yetki", nullable = false, length = 50)
    private Set<Yetki> yetkiler = new HashSet<>();

    /** Kod kullanılabilir mi: kullanılmamış, iptal edilmemiş ve süresi dolmamış. */
    public boolean gecerliMi(Instant simdi) {
        return !kullanildi && !iptalEdildi && simdi.isBefore(gecerlilikBitisi);
    }

    /** Listede gösterilecek durum. Kullanılmış kod, süresi dolsa da "kullanıldı" görünür. */
    public DavetDurumu durum(Instant simdi) {
        if (kullanildi) {
            return DavetDurumu.KULLANILDI;
        }
        if (iptalEdildi) {
            return DavetDurumu.IPTAL_EDILDI;
        }
        return simdi.isBefore(gecerlilikBitisi) ? DavetDurumu.GECERLI : DavetDurumu.SURESI_DOLDU;
    }

}
