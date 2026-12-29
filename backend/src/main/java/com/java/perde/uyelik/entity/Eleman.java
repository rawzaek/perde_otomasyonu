package com.java.perde.uyelik.entity;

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
import org.hibernate.annotations.ColumnDefault;

import java.util.HashSet;
import java.util.Set;

/**
 * Davet koduyla bir dükkana katılan çalışan. Yapabildiği işler yetkiler listesinde tutulur.
 * Dükkan ve yetkiler LAZY yüklenir: transaction içinde okunmalıdır.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Eleman extends Calisan {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @ElementCollection(fetch = FetchType.LAZY) // Entity olmayan basit değerler (enum) için ayrı bir tablo açar
    @CollectionTable(name = "eleman_yetki", joinColumns = @JoinColumn(name = "eleman_id")) // O tablonun adı ve eleman bağlantısı
    @Enumerated(EnumType.STRING) // Enum sıra numarası yerine adıyla kaydedilir
    @Column(name = "yetki", nullable = false, length = 50)
    private Set<Yetki> yetkiler = new HashSet<>();

    // Patron, ayrılan elemanın girişini kapatınca false olur. Kayıt silinmez: siparişleri ve maaş geçmişi durur.
    @ColumnDefault("true") // Var olan elemanlar bu sütun eklenirken girişe açık sayılır
    @Column(nullable = false)
    private boolean aktif = true;

}
