package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.KornisTipi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KornisTipiRepository extends JpaRepository<KornisTipi, Long> {

    // Hazır tip: dükkanı boş olan kayıt
    boolean existsByDukkanIsNullAndKod(String kod);

    boolean existsByDukkanIdAndKod(Long dukkanId, String kod);

    // Hazır tipler (dükkanı boş) ile dükkanın kendi tipleri birlikte gelir
    @Query("select t from KornisTipi t where t.dukkan is null or t.dukkan.id = :dukkanId order by t.kod")
    List<KornisTipi> hazirVeDukkanTipleri(@Param("dukkanId") Long dukkanId);

}
