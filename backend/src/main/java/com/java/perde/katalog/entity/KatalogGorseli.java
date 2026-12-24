package com.java.perde.katalog.entity;

import com.java.perde.ortak.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Katalog fotoğraflarının ortak alanları (kumaş, stor/jaluzi modeli, korniş modeli). Tablosu yoktur; alanlar
 * alt sınıfların tablolarına yazılır. Kalem başına en fazla bir fotoğraf vardır.
 * Fotoğraf kalemin tablosunda değildir: katalog listesi ya da fiyat okunurken boşuna yüklenmez.
 */
@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
public abstract class KatalogGorseli<K extends KatalogKalemi> extends BaseEntity {

    @Column(length = 50, nullable = false)
    private String icerikTuru; // ör. image/jpeg

    // byte[] PostgreSQL'de bytea olur. @Lob konmaz: o zaman dosya ayrı bir sistem tablosunda tutulurdu.
    @Column(nullable = false)
    private byte[] buyuk;

    @Column(nullable = false)
    private byte[] kucuk;

    // Fotoğrafın ait olduğu kalem. Alt sınıfta alanın adı hep "kalem" olmalı: ortak sorgular bu adı kullanır.
    public abstract K getKalem();

    public abstract void setKalem(K kalem);

}
