package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Dükkan kayıtları için veritabanı erişimi. */
@Repository
public interface DukkanRepository extends JpaRepository<Dukkan, Long> {

}
