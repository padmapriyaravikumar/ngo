package com.examly.springapp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.examly.springapp.model.VolunteerTask;
import com.examly.springapp.repository.VolunteerTaskRepository;

@Service
public class VolunteerTaskService {
    @Autowired
    VolunteerTaskRepository repo;
   public VolunteerTask createTask(VolunteerTask task)
    {
        // ......
          task.setStatus("Open");
        return repo.save(task);
    }
    public List<VolunteerTask> getAllTasks()
    {
        return repo.findAll();
    }
    public VolunteerTask applyToTask(Long id,String volunteerName)
    {
        Optional<VolunteerTask> tasks=repo.findById(id);
        if(tasks.isPresent())
        {
            VolunteerTask obj=tasks.get();
            obj.setAssignedTo(volunteerName);
            obj.setStatus("Applied");
            
            // return ResponseEntity.ok(repo.save(obj));
            return repo.save(obj);
        }
        else{
            return null;
//    return ResponseEntity.status(404).body("Task not found with id: " + id);
        }

    }
    public List<VolunteerTask> getContributions(String volunteer)
    {
        return repo.findByAssignedTo(volunteer);

    }

    
    
}
