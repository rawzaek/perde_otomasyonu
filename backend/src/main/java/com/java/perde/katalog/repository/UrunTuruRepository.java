package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.uyelik.entity.Dukkan;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UrunTuruRepository extends JpaRepository<UrunTuru, Long> {

    boolean existsByDukkanIdAndAd(Long dukkanId, String ad);

    List<UrunTuru> findByDukkanIdOrderByAd(Long dukkanId);

    // Başka dükkanın ürün türü bulunamaz (boş döner)
    Optional<UrunTuru> findByIdAndDukkanId(Long id, Long dukkanId);

    // Dükkanın verilen ailedeki ilk ürün türü
    Optional<UrunTuru> findFirstByDukkanIdAndAileOrderById(Long dukkanId, UrunAilesi aile);

    // Dükkan satırını işlem bitene kadar kilitler (SELECT ... FOR UPDATE)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Dukkan d where d.id = :dukkanId")
    Dukkan dukkaniKilitle(@Param("dukkanId") Long dukkanId);

}
