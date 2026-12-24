package com.java.perde.uretim.repository;

import com.java.perde.uretim.entity.TerziFiyatKalemi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TerziFiyatKalemiRepository extends JpaRepository<TerziFiyatKalemi, Long> {

    // Başka terzinin kalemi bulunamaz (boş döner)
    Optional<TerziFiyatKalemi> findByIdAndListeTerziId(Long id, Long terziId);

    boolean existsByListeIdAndAd(Long listeId, String ad);

    // Güncellemede kayıt kendi adıyla çakışmış sayılmasın diye kendi id'si hariç tutulur
    boolean existsByListeIdAndAdAndIdNot(Long listeId, String ad, Long id);

}
