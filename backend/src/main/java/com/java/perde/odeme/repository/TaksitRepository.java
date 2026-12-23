package com.java.perde.odeme.repository;

import com.java.perde.odeme.entity.Taksit;
import com.java.perde.odeme.enums.TaksitDurumu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaksitRepository extends JpaRepository<Taksit, Long> {

    List<Taksit> findByPlanIdOrderByTaksitNo(Long planId);

    // Dükkanın ödenmemiş bütün taksitleri, vadesi en yakın olan üstte. Plan, sipariş ve müşteri aynı sorguda yüklenir.
    @EntityGraph(attributePaths = {"plan", "plan.siparis", "plan.siparis.musteri"})
    List<Taksit> findByPlanSiparisDukkanIdAndDurumNotOrderByVadeTarihiAscIdAsc(Long dukkanId, TaksitDurumu durum);

    // Taksitin siparişi; başka dükkanın taksiti bulunamaz
    @Query("select t.plan.siparis.id from Taksit t where t.id = :id and t.plan.siparis.dukkan.id = :dukkanId")
    Optional<Long> siparisIdBul(@Param("id") Long id, @Param("dukkanId") Long dukkanId);

}
