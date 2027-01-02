package com.java.perde.bildirim.repository;

import com.java.perde.bildirim.entity.Bildirim;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BildirimRepository extends JpaRepository<Bildirim, Long> {

    // Kişinin verilen id'den eski bildirimleri, en yeni üstte. Siparişler aynı sorguda gelir.
    @EntityGraph(attributePaths = "siparis")
    List<Bildirim> findByAliciIdAndIdLessThanOrderByIdDesc(Long aliciId, Long oncekiId, Limit enFazla);

    long countByAliciIdAndOkunduFalse(Long aliciId);

    Optional<Bildirim> findByIdAndAliciId(Long id, Long aliciId);

    // Tek sorguda günceller; bildirimler tek tek yüklenmez
    @Modifying
    @Query("update Bildirim b set b.okundu = true where b.alici.id = :aliciId and b.okundu = false")
    void hepsiniOkunduYap(Long aliciId);

}
