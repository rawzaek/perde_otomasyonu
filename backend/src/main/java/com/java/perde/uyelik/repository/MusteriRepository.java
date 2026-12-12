package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.Musteri;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MusteriRepository extends JpaRepository<Musteri, Long> {

    // Başka dükkanın müşterisi bulunamaz (boş döner)
    Optional<Musteri> findByIdAndDukkanId(Long id, Long dukkanId);

}
