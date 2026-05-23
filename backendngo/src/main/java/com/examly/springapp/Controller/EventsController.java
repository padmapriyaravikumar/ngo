package com.examly.springapp.Controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.examly.springapp.model.Events;
import com.examly.springapp.service.EventService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/events")
public class EventsController {
    @Autowired
    EventService service;

    @PreAuthorize("hasRole('NGO')")
    @PostMapping("/postevents")
    public ResponseEntity<String> postevents(@RequestBody Events data) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return service.createEvent(data, email);
    }

    @PreAuthorize("hasRole('NGO')")
    @PutMapping("/updateevents")
    public ResponseEntity<String> updateEvents(@RequestParam int id, @RequestParam String status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return service.updateEvents(id, status);
    }

    @PreAuthorize("hasRole('NGO')")
    @GetMapping("/geteventbyngo")
    public List<Events> geteventngo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return service.getEventByNgo(email);
    }
}
