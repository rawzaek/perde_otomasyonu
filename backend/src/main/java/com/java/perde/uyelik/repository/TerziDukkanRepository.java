package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.TerziDukkan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TerziDukkanRepository extends JpaRepository<TerziDukkan, Long> {

    boolean existsByTerziIdAndDukkanId(Long terziId, Long dukkanId);

}
