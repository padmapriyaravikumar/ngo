package com.examly.springapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.examly.springapp.model.VolunteerTask;

@Repository
public interface VolunteerTaskRepository extends JpaRepository<VolunteerTask, Long> {

    List<VolunteerTask> findByAssignedTo(String volunteer);

    List<VolunteerTask> findByPostedBy(String volunteer);

}
