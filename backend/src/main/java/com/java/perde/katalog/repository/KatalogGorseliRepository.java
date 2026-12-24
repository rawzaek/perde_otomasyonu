package com.java.perde.katalog.repository;

import com.java.perde.katalog.dto.response.GorselIcerigi;
import com.java.perde.katalog.entity.KatalogGorseli;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;
import java.util.Set;

/**
 * Üç fotoğraf tablosunun ortak sorguları. #{#entityName} yerine alt arayüzün entity adı gelir
 * (ör. KumasGorseli). NoRepositoryBean: Spring bu arayüzün kendisi için nesne üretmez.
 */
@NoRepositoryBean
public interface KatalogGorseliRepository<G extends KatalogGorseli<?>> extends JpaRepository<G, Long> {

    @Query("select g from #{#entityName} g where g.kalem.id = :kalemId")
    Optional<G> kaleminGorseli(Long kalemId);

    @Query("select count(g) > 0 from #{#entityName} g where g.kalem.id = :kalemId")
    boolean gorselVarMi(Long kalemId);

    // Dükkanın fotoğrafı olan kalemleri. Yalnız id'ler okunur, fotoğrafların kendisi yüklenmez.
    @Query("select g.kalem.id from #{#entityName} g where g.kalem.dukkan.id = :dukkanId")
    Set<Long> gorseliOlanlar(Long dukkanId);

    // Yalnız istenen boy okunur. Başka dükkanın fotoğrafı bulunamaz (boş döner).
    @Query("""
            select new com.java.perde.katalog.dto.response.GorselIcerigi(g.icerikTuru, g.kucuk)
            from #{#entityName} g where g.kalem.id = :kalemId and g.kalem.dukkan.id = :dukkanId""")
    Optional<GorselIcerigi> kucukGorsel(Long dukkanId, Long kalemId);

    @Query("""
            select new com.java.perde.katalog.dto.response.GorselIcerigi(g.icerikTuru, g.buyuk)
            from #{#entityName} g where g.kalem.id = :kalemId and g.kalem.dukkan.id = :dukkanId""")
    Optional<GorselIcerigi> buyukGorsel(Long dukkanId, Long kalemId);

}
