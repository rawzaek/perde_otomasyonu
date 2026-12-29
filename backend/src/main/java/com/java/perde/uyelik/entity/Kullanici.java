package com.java.perde.uyelik.entity;

import com.java.perde.ortak.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sistemdeki herkesin ortak bilgileri (ad, soyad, telefon).
 * Soyut sınıf; gerçek kişiler alt sınıflardan oluşur: Kullanici -> Calisan -> Patron.
 * JOINED: her sınıf kendi tablosuna yazılır. Sonradan değiştirilirse tablolar elle düzeltilmelidir.
 */
@Entity // Veritabanında bir tabloya karşılık gelir
@Inheritance(strategy = InheritanceType.JOINED) // Alt sınıflar kendi tablolarına yazılır, id ile bu tabloya bağlanır
@Getter // Lombok: getter üretir
@Setter // Lombok: setter üretir
@NoArgsConstructor // Lombok: parametresiz constructor üretir (JPA için gerekli)
public abstract class Kullanici extends BaseEntity {

    @Column(length = 100, nullable = false) // En fazla 100 karakter, boş olamaz
    private String ad;

    @Column(length = 100, nullable = false)
    private String soyad;

    @Column(length = 20, nullable = false)
    private String telefon;

    // Telegram'ın kişiye verdiği sohbet kimliği. Müşteri dahil herkes bağlayabilir; bağlamayanda boştur.
    private Long telegramSohbetId;

}
