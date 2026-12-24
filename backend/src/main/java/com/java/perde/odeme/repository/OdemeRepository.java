package com.java.perde.odeme.repository;

import com.java.perde.odeme.entity.Odeme;
import com.java.perde.odeme.enums.OdemeDurumu;
import com.java.perde.siparis.entity.Siparis;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface OdemeRepository extends JpaRepository<Odeme, Long> {

    @EntityGraph(attributePaths = {"alanCalisan", "taksit"})
    List<Odeme> findBySiparisIdOrderById(Long siparisId);

    // Dükkanın belirli durumdaki ödemeleri (IBAN teyit ekranı). Müşteri ve çalışan aynı sorguda yüklenir.
    @EntityGraph(attributePaths = {"siparis", "siparis.musteri", "alanCalisan", "taksit"})
    List<Odeme> findBySiparisDukkanIdAndDurumOrderById(Long dukkanId, OdemeDurumu durum);

    // Ödemenin siparişi; başka dükkanın ödemesi bulunamaz
    @Query("select o.siparis.id from Odeme o where o.id = :id and o.siparis.dukkan.id = :dukkanId")
    Optional<Long> siparisIdBul(@Param("id") Long id, @Param("dukkanId") Long dukkanId);

    // coalesce: hiç ödeme yoksa null yerine 0 döner
    @Query("select coalesce(sum(o.tutar), 0) from Odeme o where o.siparis.id = :siparisId and o.durum = :durum")
    BigDecimal toplam(@Param("siparisId") Long siparisId, @Param("durum") OdemeDurumu durum);

    // Sipariş satırını işlem bitene kadar kilitler (SELECT ... FOR UPDATE). Aynı siparişe aynı anda iki ödeme girilirse
    // ikincisi birincinin bitmesini bekler; böylece kalan tutardan fazlası alınamaz.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Siparis s where s.id = :siparisId and s.dukkan.id = :dukkanId")
    Optional<Siparis> siparisiKilitle(@Param("siparisId") Long siparisId, @Param("dukkanId") Long dukkanId);

    // Plan silinmeden önce, o plana ait (reddedilmiş) ödemelerin taksit bağlantısını kaldırır
    @Modifying(flushAutomatically = true)
    @Query("update Odeme o set o.taksit = null where o.taksit.id in (select t.id from Taksit t where t.plan.id = :planId)")
    void taksitBaglantisiniKaldir(@Param("planId") Long planId);

}
