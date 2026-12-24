package com.java.perde.finans.repository;

import com.java.perde.finans.entity.Gider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface GiderRepository extends JpaRepository<Gider, Long> {

    // İki tarih arasındaki giderler (sınırlar dahil), en yeni üstte
    List<Gider> findByDukkanIdAndTarihBetweenOrderByTarihDescIdDesc(Long dukkanId, LocalDate ilk, LocalDate son);

    Optional<Gider> findByIdAndDukkanId(Long id, Long dukkanId);

}
