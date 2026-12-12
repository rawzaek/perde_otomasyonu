package com.java.perde.uyelik.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dükkanın patronu; "Dükkan oluştur" ile kayıt olan kişi.
 * Dükkan LAZY yüklenir: patron.getDukkan() transaction içinde çağrılmalıdır.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Patron extends Calisan {

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // Çok patron -> bir dükkan; dükkan, kullanılınca yüklenir; boş olamaz
    @JoinColumn(name = "dukkan_id", nullable = false) // Tablodaki bağlantı sütununun adı
    private Dukkan dukkan;

}
