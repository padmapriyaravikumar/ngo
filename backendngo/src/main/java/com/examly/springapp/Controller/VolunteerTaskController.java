package com.examly.springapp.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.examly.springapp.model.VolunteerTask;
import com.examly.springapp.service.VolunteerTaskService;

@RestController
@RequestMapping("/api")
public class VolunteerTaskController {
    @Autowired
    VolunteerTaskService service;

    @PostMapping("/tasks")
    public VolunteerTask create(@RequestBody VolunteerTask task) {
        return service.createTask(task);
    }

    @GetMapping("/tasks")
    public List<VolunteerTask> get() {
        return service.getAllTasks();
    }

    @PostMapping("/apply/{id}")
    public VolunteerTask apply(@PathVariable Long id, @RequestParam String volunteerName) {
        return service.applyToTask(id, volunteerName);
    }

    @GetMapping("/contributions")
    public List<VolunteerTask> contributions(@RequestParam String volunteerName) {
        return service.getContributions(volunteerName);
    }

}
