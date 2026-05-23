package com.examly.springapp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

import com.examly.springapp.dto.ProgressDetailsProjection;
import com.examly.springapp.model.ProgressEntity;

@Repository
public interface ProgressRepository extends JpaRepository<ProgressEntity, Integer> {

    List<ProgressEntity> findByVolunteerid(int volunteerid);

    Optional<ProgressEntity> findByApplicationid(int applicationid);

    @Query(value = "SELECT e.title AS eventName, " +
            "       v.name AS volunteerName, " +
            "       p.id AS Progressid, " +
            "       p.documents AS documents, " +
            "       p.taskstatus AS taskStatus, " +
            "       p.description AS description, " +
            "       p.ngoverfication AS ngoVerification " +
            "FROM progress p " +
            "JOIN volunteer v ON p.volunteer_id = v.id " +
            "JOIN events e ON p.eventid = e.id " +
            "WHERE p.ngoid = :ngoid", nativeQuery = true)
    List<ProgressDetailsProjection> getProgressDetailsByNgo(int ngoid);

}
