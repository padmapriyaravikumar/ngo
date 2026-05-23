package com.examly.springapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.examly.springapp.model.NgoEntity;

@Repository
public interface NgoRepository extends JpaRepository<NgoEntity, Integer> {

    boolean existsByEmail(String email);

    @Query("select password from NgoEntity as n where n.email=:email")
    String fetchPassword(String email);

    NgoEntity findByEmail(String email);

    @Query("select name from NgoEntity as n where n.id=:ngoid")
    String getNgoName(int ngoid);

}
