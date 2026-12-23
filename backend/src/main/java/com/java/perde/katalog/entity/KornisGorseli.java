package com.java.perde.katalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Korniş modelinin fotoğrafı. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class KornisGorseli extends KatalogGorseli<KornisModeli> {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kornis_modeli_id", nullable = false, unique = true)
    private KornisModeli kalem;

}
