package com.examly.springapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.examly.springapp.model.Events;

@Repository
public interface EventRepository extends JpaRepository<Events, Integer> {

    List<Events> findByLocation(String location);

    List<Events> findByLocationContains(String location);

    List<Events> findByNgoentity_NameContains(String ngoname);

    Events findByTitleContains(String eventname);

    @Query("select title from Events as e where e.id=:eventid")
    String getEventname(int eventid);

    List<Events> findByNgoentity_Id(int ngoId);

}
