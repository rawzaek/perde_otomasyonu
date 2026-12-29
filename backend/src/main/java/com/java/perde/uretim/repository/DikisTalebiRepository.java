package com.java.perde.uretim.repository;

import com.java.perde.uretim.entity.DikisTalebi;
import com.java.perde.uretim.enums.DikisTalebiDurumKodu;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DikisTalebiRepository extends JpaRepository<DikisTalebi, Long> {

    // Siparişin iptal edilmemiş talebi; bir siparişte en fazla bir tane olur
    default Optional<DikisTalebi> gecerliTalep(Long siparisId) {
        return findFirstBySiparisIdAndDurumNotOrderByIdDesc(siparisId, DikisTalebiDurumKodu.IPTAL_EDILDI);
    }

    // Siparişin henüz bitmemiş (bekleyen ya da dikilen) talebi
    default Optional<DikisTalebi> bitmemisTalep(Long siparisId) {
        return findFirstBySiparisIdAndDurumInOrderByIdDesc(siparisId,
                List.of(DikisTalebiDurumKodu.BEKLIYOR, DikisTalebiDurumKodu.KABUL_EDILDI));
    }

    Optional<DikisTalebi> findFirstBySiparisIdAndDurumNotOrderByIdDesc(Long siparisId, DikisTalebiDurumKodu durum);

    Optional<DikisTalebi> findFirstBySiparisIdAndDurumInOrderByIdDesc(Long siparisId, Collection<DikisTalebiDurumKodu> durumlar);

    // Terzinin gördüğü işler, en yeni üstte: kendisine gönderilip kimsenin almadıkları ve kendi aldıkları.
    @EntityGraph(attributePaths = {"siparis", "siparis.dukkan"})
    @Query("""
            select t from DikisTalebi t
            where t.kabulEden.id = :terziId
               or (t.durum = com.java.perde.uretim.enums.DikisTalebiDurumKodu.BEKLIYOR
                   and exists (select 1 from t.terziler z where z.id = :terziId))
            order by t.id desc""")
    List<DikisTalebi> terzininIsleri(@Param("terziId") Long terziId);

    // Talep bu terziye gönderilmediyse boş döner
    @Query("select t from DikisTalebi t join t.terziler z where t.id = :id and z.id = :terziId")
    Optional<DikisTalebi> terziyeGonderilen(@Param("id") Long id, @Param("terziId") Long terziId);

}
