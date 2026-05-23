package com.examly.springapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.examly.springapp.model.VolunteerEntity;

@Repository
public interface VolunteerRepository extends JpaRepository<VolunteerEntity, Integer> {

    boolean existsByEmail(String email);

    @Query("select password from VolunteerEntity as v where v.email=:email")
    String fetchPassword(String email);

    VolunteerEntity findByEmail(String email);

    @Query("select name from VolunteerEntity as v where v.id=:volid")
    String getVolunteername(int volid);

    Object findByName(String username);

}
