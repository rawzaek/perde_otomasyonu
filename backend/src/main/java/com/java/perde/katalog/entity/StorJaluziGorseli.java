package com.java.perde.katalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Stor/jaluzi modelinin fotoğrafı. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class StorJaluziGorseli extends KatalogGorseli<StorJaluziModeli> {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stor_jaluzi_modeli_id", nullable = false, unique = true)
    private StorJaluziModeli kalem;

}
