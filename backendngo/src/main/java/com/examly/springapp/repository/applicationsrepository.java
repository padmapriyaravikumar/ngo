package com.examly.springapp.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.examly.springapp.dto.ApplicationEventProjection;
import com.examly.springapp.model.ApplicationEntity;

@Repository
public interface applicationsrepository extends JpaRepository<ApplicationEntity, Integer> {

    Page findByEventId(int eventid, Pageable page);

    boolean existsByVolunteer_Id(int volid);

    @Query(value = "SELECT a.id AS id,e.title AS eventName, a.approvedby AS approvedby,a.assigntask AS task,a.event_id AS eventid,  p.taskstatus AS progressStatus, p.ngoverfication AS ngoVerification FROM applicationvolunteer a JOIN events e ON a.event_id = e.id LEFT JOIN progress p ON p.applicationid = a.id  WHERE a.volunteer_id = :volunteerId    ", nativeQuery = true)
    List<ApplicationEventProjection> findApplicationsWithEventName(@Param("volunteerId") int volunteerId);

    List<ApplicationEntity> findByVolunteer_Id(int volid);

}
