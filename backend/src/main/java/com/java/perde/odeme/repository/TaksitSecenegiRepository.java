package com.java.perde.odeme.repository;

import com.java.perde.odeme.entity.TaksitSecenegi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaksitSecenegiRepository extends JpaRepository<TaksitSecenegi, Long> {

    List<TaksitSecenegi> findByDukkanIdOrderByTaksitSayisiAscIdAsc(Long dukkanId);

    // Başka dükkanın seçeneği bulunamaz (boş döner)
    Optional<TaksitSecenegi> findByIdAndDukkanId(Long id, Long dukkanId);

}
