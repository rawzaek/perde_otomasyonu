package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.Terzi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TerziRepository extends JpaRepository<Terzi, Long> {

}
