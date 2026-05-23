package com.examly.springapp.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.examly.springapp.dto.ProgressDetailsProjection;
import com.examly.springapp.model.Events;
import com.examly.springapp.model.NgoEntity;
import com.examly.springapp.model.ProgressEntity;
import com.examly.springapp.model.VolunteerEntity;
import com.examly.springapp.repository.EventRepository;
import com.examly.springapp.repository.NgoRepository;
import com.examly.springapp.repository.ProgressRepository;
import com.examly.springapp.repository.VolunteerRepository;

@Service
public class ProgressService {

    @Autowired
    EventRepository eventrepository;
    @Autowired
    ProgressRepository progressrepository;
    @Autowired
    VolunteerRepository volunteerRepository;
    @Autowired
    NgoRepository ngorepository;

    public ResponseEntity<String> createprogress(int eventid, String documents, String taskstatus, String email) {
        Optional<Events> events = eventrepository.findById(eventid);
        if (events.isPresent()) {
            Events event = events.get();
            int ngoid = event.getNgoentity().getId();
            VolunteerEntity vol = volunteerRepository.findByEmail(email);
            int volid = vol.getId();
            // Integer volid = (Integer) session.getAttribute("volunteerid");
            // if (volid == null)
            // return new ResponseEntity<>("Volunteer does not login",
            // HttpStatus.UNAUTHORIZED);
            ProgressEntity obj = new ProgressEntity();
            obj.setNgoid(ngoid);
            obj.setDescription(documents);
            obj.setEventid(eventid);
            obj.setTaskstatus(taskstatus);
            obj.setVolunteerid(volid);
            progressrepository.save(obj);
            return new ResponseEntity<>("Posted Sucessfully", HttpStatus.OK);

        } else
            return new ResponseEntity<>("event does not exist", HttpStatus.NOT_FOUND);
    }

    public ResponseEntity<String> updateprogress(int progressid, String description, String taskstatus) {
        Optional<ProgressEntity> Progress = progressrepository.findById(progressid);
        if (Progress.isPresent()) {
            ProgressEntity obj = Progress.get();
            obj.setDescription(description);
            obj.setTaskstatus(taskstatus);
            progressrepository.save(obj);
            return new ResponseEntity<>("updated Sucessfully", HttpStatus.OK);

        } else
            return new ResponseEntity<>("progress does not exist", HttpStatus.NOT_FOUND);
    }

    public ResponseEntity<String> updatedocuments(int progressid, MultipartFile documents, String taskstatus) {
        Optional<ProgressEntity> Progress = progressrepository.findById(progressid);
        if (Progress.isPresent()) {
            ProgressEntity obj = Progress.get();
            try {
                obj.setDocuments(documents.getBytes());

            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
            obj.setTaskstatus(taskstatus);
            progressrepository.save(obj);
            return new ResponseEntity<>("updated Sucessfully", HttpStatus.OK);

        } else
            return new ResponseEntity<>("progress does not exist", HttpStatus.NOT_FOUND);
    }

    public List<ProgressEntity> getProgressByVolunteerId(int volunteerid) {
        return progressrepository.findByVolunteerid(volunteerid);
    }

    public ResponseEntity<String> createOrUpdateProgress(
            int applicationid,
            int eventid,
            String description,
            String taskstatus,
            MultipartFile documents,
            String email) throws IOException {

        // 1. Find event
        Optional<Events> eventOpt = eventrepository.findById(eventid);
        if (!eventOpt.isPresent()) {
            return new ResponseEntity<>("Event does not exist", HttpStatus.NOT_FOUND);
        }
        Events event = eventOpt.get();
        int ngoid = event.getNgoentity().getId();

        VolunteerEntity vol = volunteerRepository.findByEmail(email);
        if (vol == null) {
            return new ResponseEntity<>("Volunteer not found", HttpStatus.NOT_FOUND);
        }
        int volid = vol.getId();

        Optional<ProgressEntity> existingProgress = progressrepository.findByApplicationid(applicationid);

        ProgressEntity obj;
        if (existingProgress.isPresent()) {

            obj = existingProgress.get();
        } else {

            obj = new ProgressEntity();
            obj.setNgoid(ngoid);
            obj.setEventid(eventid);
            obj.setVolunteerid(volid);
            obj.setApplicationid(applicationid);
        }

        if (description != null && !description.isEmpty()) {
            obj.setDescription(description);
        }

        if (taskstatus != null && !taskstatus.isEmpty()) {
            obj.setTaskstatus(taskstatus);
        }

        if (documents != null && !documents.isEmpty()) {
            obj.setDocuments(documents.getBytes());
        }

        progressrepository.save(obj);

        return new ResponseEntity<>(existingProgress.isPresent() ? "Updated successfully" : "Created successfully",
                HttpStatus.OK);
    }

    public ResponseEntity<String> verifyProgress(int progressid, String status) {
        Optional<ProgressEntity> progress = progressrepository.findById(progressid);

        if (progress.isPresent()) {
            ProgressEntity pro = progress.get();

            if (status.equalsIgnoreCase("verify")) {
                pro.setNgoverification("verified");
                progressrepository.save(pro);
                return new ResponseEntity<>("Verified Succesfully", HttpStatus.OK);

            } else if (status.equalsIgnoreCase("incomplete")) {
                pro.setNgoverification("incomplete");
                progressrepository.save(pro);
                return new ResponseEntity<>("progress incomplete", HttpStatus.OK);

            }
            // }
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }

    public ResponseEntity<?> getProgressByNgo(String email) {
        NgoEntity ngoent = ngorepository.findByEmail(email);
        int ngoid = ngoent.getId();
        progressrepository.getProgressDetailsByNgo(ngoid);
        return new ResponseEntity<>(progressrepository.getProgressDetailsByNgo(ngoid), HttpStatus.OK);

    }
}
