package com.java.perde.finans.repository;

import com.java.perde.finans.entity.MaasOdemesi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaasOdemesiRepository extends JpaRepository<MaasOdemesi, Long> {

    // Dükkanın bir aya ait bütün maaş ve avans ödemeleri
    List<MaasOdemesi> findByElemanDukkanIdAndDonemOrderByOdemeTarihiAscIdAsc(Long dukkanId, LocalDate donem);

    @Query("select coalesce(sum(o.tutar), 0) from MaasOdemesi o where o.eleman.id = :elemanId and o.donem = :donem")
    BigDecimal donemToplami(@Param("elemanId") Long elemanId, @Param("donem") LocalDate donem);

    Optional<MaasOdemesi> findByIdAndElemanDukkanId(Long id, Long dukkanId);

}
