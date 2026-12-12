package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.Tedarikci;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TedarikciRepository extends JpaRepository<Tedarikci, Long> {

    boolean existsByDukkanIdAndAd(Long dukkanId, String ad);

    List<Tedarikci> findByDukkanIdOrderByAd(Long dukkanId);

    // Başka dükkanın tedarikçisi bulunamaz (boş döner)
    Optional<Tedarikci> findByIdAndDukkanId(Long id, Long dukkanId);

}
