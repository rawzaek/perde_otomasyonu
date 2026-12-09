package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.KarKurali;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KarKuraliRepository extends JpaRepository<KarKurali, Long> {

    Optional<KarKurali> findByDukkanIdAndUrunTuruId(Long dukkanId, Long urunTuruId);

    // EntityGraph: ürün türü aynı sorguda yüklenir; ürün türü adına göre sıralanır
    @EntityGraph(attributePaths = "urunTuru")
    List<KarKurali> findByDukkanIdOrderByUrunTuruAd(Long dukkanId);

}
