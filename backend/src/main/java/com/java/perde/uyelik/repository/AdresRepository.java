package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.Adres;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AdresRepository extends JpaRepository<Adres, Long> {

    // Adres o müşterinin değilse bulunamaz (boş döner)
    Optional<Adres> findByIdAndMusteriId(Long id, Long musteriId);

}
