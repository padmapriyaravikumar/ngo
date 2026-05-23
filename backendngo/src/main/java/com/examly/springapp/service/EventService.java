package com.examly.springapp.service;

import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.examly.springapp.model.Events;
import com.examly.springapp.model.NgoEntity;
import com.examly.springapp.repository.EventRepository;
import com.examly.springapp.repository.NgoRepository;

@Service
public class EventService {

    @Autowired
    EventRepository repository;
    @Autowired
    NgoRepository ngorepository;

    public ResponseEntity<String> createEvent(Events data, String email) {

        NgoEntity ngo = ngorepository.findByEmail(email);

        if (ngo == null)
            return new ResponseEntity<>("ngo does not exist", HttpStatus.CREATED);

        int ngoid = ngo.getId();

        data.setNgoentity(ngo);

        repository.save(data);

        return new ResponseEntity<>("Posted Successfully", HttpStatus.CREATED);
    }

    public List<Events> searchEvent() {
        return repository.findAll();
    }

    public List<Events> searchEventByNgo(String location) {
        return repository.findByLocationContains(location);
        // throw new UnsupportedOperationException("Unimplemented method
        // 'searchEventByNgo'");
    }

    public ResponseEntity<String> updateEvents(int id, String status) {
        Optional<Events> obj = repository.findById(id);
        if (obj.isPresent()) {
            Events event = obj.get();
            event.setEventstatus(status);
            repository.save(event);
            return new ResponseEntity<>("Updated sucessfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Event does not exists", HttpStatus.NOT_FOUND);
        }
    }

    public List<Events> searchEventByName(String ngoname) {

        return repository.findByNgoentity_NameContains(ngoname);
    }

    public List<Events> getEventByNgo(String email) {
        NgoEntity ngoentity = ngorepository.findByEmail(email);
        int ngoid = ngoentity.getId();
        return repository.findByNgoentity_Id(ngoid);

    }

}
