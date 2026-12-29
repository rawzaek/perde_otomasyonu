package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.Eleman;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Eleman kayıtları için veritabanı erişimi. */
@Repository
public interface ElemanRepository extends JpaRepository<Eleman, Long> {

    // Dükkanın elemanları, ada göre. EntityGraph yetkileri aynı sorguda getirir; yoksa her eleman için ayrı sorgu atılırdı.
    @EntityGraph(attributePaths = {"yetkiler", "dukkan"})
    @Query("select e from Eleman e where e.dukkan.id = :dukkanId order by e.ad, e.soyad, e.id")
    List<Eleman> dukkaninElemanlari(@Param("dukkanId") Long dukkanId);

    // Elemanı işlem bitene kadar kilitler: aynı anda gelen iki yetki değişikliği birbirine karışmaz.
    // Dükkan da sorguda: patron başka dükkanın elemanını bulamaz.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Eleman e where e.id = :elemanId and e.dukkan.id = :dukkanId")
    Optional<Eleman> dukkaninElemaniniKilitle(@Param("elemanId") Long elemanId, @Param("dukkanId") Long dukkanId);

}
