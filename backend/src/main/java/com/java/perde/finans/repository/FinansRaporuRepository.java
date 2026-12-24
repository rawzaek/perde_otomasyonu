package com.java.perde.finans.repository;

import com.java.perde.finans.entity.Gider;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Aylık finans raporunun SQL sorguları (nativeQuery: JPQL değil, doğrudan PostgreSQL).
 * Rapor kasa esasına göredir: para hangi gün girip çıktıysa o ayda sayılır.
 */
public interface FinansRaporuRepository extends org.springframework.data.repository.Repository<Gider, Long> {

    /** Bir ayın toplamları. Getter adları sorgudaki sütun adlarıyla aynıdır. */
    interface AyToplami {
        String getAy();

        BigDecimal getTahsilat();

        BigDecimal getGider();

        BigDecimal getMaas();
    }

    /** Bir grup (ödeme yöntemi ya da gider kategorisi) ve toplamı. */
    interface GrupToplami {
        String getGrup();

        BigDecimal getToplam();
    }

    // generate_series her ay için bir satır üretir; LEFT JOIN sayesinde hiç hareket olmayan ay da 0 ile listelenir.
    // Üç toplam ayrı alt sorgularda hesaplanır: tablolar doğrudan birleştirilseydi satırlar çoğalır, toplamlar şişerdi.
    @Query(nativeQuery = true, value = """
            SELECT to_char(a.ay, 'YYYY-MM')  AS ay,
                   COALESCE(t.toplam, 0)     AS tahsilat,
                   COALESCE(g.toplam, 0)     AS gider,
                   COALESCE(m.toplam, 0)     AS maas
            FROM (SELECT CAST(generate_series(CAST(:ilkAy AS timestamp), CAST(:sonAy AS timestamp),
                                              INTERVAL '1 month') AS date) AS ay) a
            LEFT JOIN (SELECT CAST(date_trunc('month', o.tahsil_tarihi) AS date) AS ay, SUM(o.tutar) AS toplam
                       FROM odeme o
                       JOIN siparis s ON s.id = o.siparis_id
                       WHERE s.dukkan_id = :dukkanId AND o.durum = 'ONAYLANDI'
                       GROUP BY 1) t ON t.ay = a.ay
            LEFT JOIN (SELECT CAST(date_trunc('month', gi.tarih) AS date) AS ay, SUM(gi.tutar) AS toplam
                       FROM gider gi
                       WHERE gi.dukkan_id = :dukkanId
                       GROUP BY 1) g ON g.ay = a.ay
            LEFT JOIN (SELECT CAST(date_trunc('month', mo.odeme_tarihi) AS date) AS ay, SUM(mo.tutar) AS toplam
                       FROM maas_odemesi mo
                       JOIN eleman e ON e.id = mo.eleman_id
                       WHERE e.dukkan_id = :dukkanId
                       GROUP BY 1) m ON m.ay = a.ay
            ORDER BY a.ay
            """)
    List<AyToplami> aylikToplamlar(@Param("dukkanId") Long dukkanId,
                                   @Param("ilkAy") LocalDate ilkAy, @Param("sonAy") LocalDate sonAy);

    // Ayın tahsilatı, ödeme yöntemine göre
    @Query(nativeQuery = true, value = """
            SELECT o.yontem AS grup, SUM(o.tutar) AS toplam
            FROM odeme o
            JOIN siparis s ON s.id = o.siparis_id
            WHERE s.dukkan_id = :dukkanId AND o.durum = 'ONAYLANDI' AND o.tahsil_tarihi BETWEEN :ilkGun AND :sonGun
            GROUP BY o.yontem
            ORDER BY toplam DESC
            """)
    List<GrupToplami> yontemeGoreTahsilat(@Param("dukkanId") Long dukkanId,
                                          @Param("ilkGun") LocalDate ilkGun, @Param("sonGun") LocalDate sonGun);

    // Ayın giderleri, kategoriye göre
    @Query(nativeQuery = true, value = """
            SELECT g.kategori AS grup, SUM(g.tutar) AS toplam
            FROM gider g
            WHERE g.dukkan_id = :dukkanId AND g.tarih BETWEEN :ilkGun AND :sonGun
            GROUP BY g.kategori
            ORDER BY toplam DESC
            """)
    List<GrupToplami> kategoriyeGoreGider(@Param("dukkanId") Long dukkanId,
                                          @Param("ilkGun") LocalDate ilkGun, @Param("sonGun") LocalDate sonGun);

}
