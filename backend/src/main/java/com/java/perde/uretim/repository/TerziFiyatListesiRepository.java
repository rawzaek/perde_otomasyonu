package com.java.perde.uretim.repository;

import com.java.perde.uretim.entity.TerziFiyatListesi;
import com.java.perde.uyelik.entity.Terzi;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TerziFiyatListesiRepository extends JpaRepository<TerziFiyatListesi, Long> {

    // Terzinin ana listesi
    Optional<TerziFiyatListesi> findByTerziIdAndDukkanIsNull(Long terziId);

    Optional<TerziFiyatListesi> findByTerziIdAndDukkanId(Long terziId, Long dukkanId);

    // @EntityGraph: kalemler aynı sorguda yüklenir (her liste için ayrı sorgu olmasın)
    @EntityGraph(attributePaths = "kalemler")
    List<TerziFiyatListesi> findByTerziId(Long terziId);

    @EntityGraph(attributePaths = "kalemler")
    List<TerziFiyatListesi> findByDukkanId(Long dukkanId);

    // Terzi satırını işlem bitene kadar kilitler: aynı anda gelen iki istek iki ana liste açamaz.
    // (Benzersizlik kısıtı bunu önlemez: veritabanı boş (null) dükkanları birbirinden farklı sayar.)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Terzi t where t.id = :terziId")
    Optional<Terzi> terziyiKilitle(@Param("terziId") Long terziId);

}
