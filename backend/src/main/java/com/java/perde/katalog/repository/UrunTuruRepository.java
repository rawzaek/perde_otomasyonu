package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.UrunTuru;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UrunTuruRepository extends JpaRepository<UrunTuru, Long> {

    boolean existsByDukkanIdAndAd(Long dukkanId, String ad);

    List<UrunTuru> findByDukkanIdOrderByAd(Long dukkanId);

    // Başka dükkanın ürün türü bulunamaz (boş döner)
    Optional<UrunTuru> findByIdAndDukkanId(Long id, Long dukkanId);

}
