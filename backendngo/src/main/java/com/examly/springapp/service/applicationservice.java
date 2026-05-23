package com.examly.springapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.examly.springapp.model.ApplicationEntity;
import com.examly.springapp.model.Events;
import com.examly.springapp.model.NgoEntity;
import com.examly.springapp.model.VolunteerEntity;
import com.examly.springapp.repository.EventRepository;
import com.examly.springapp.repository.VolunteerRepository;
import com.examly.springapp.repository.applicationsrepository;

@Service
public class applicationservice {

   @Autowired
   EventRepository eventrepository;
   @Autowired
   applicationsrepository applyrepository;
   @Autowired
   VolunteerRepository volunteerRepository;

   public ResponseEntity<String> applyEvent(int eventid, String email) {
      Optional<Events> eventsOpt = eventrepository.findById(eventid);
      if (!eventsOpt.isPresent()) {
         return new ResponseEntity<>("Event does not exist", HttpStatus.NOT_FOUND);
      }

      Events event = eventsOpt.get();
      NgoEntity ngo = event.getNgoentity();
      int ngoid = ngo.getId();

      VolunteerEntity vol = volunteerRepository.findByEmail(email);
      if (vol == null) {
         return new ResponseEntity<>("Volunteer does not login", HttpStatus.UNAUTHORIZED);
      }
      int volid = vol.getId();
      List<ApplicationEntity> application = applyrepository.findByVolunteer_Id(volid);
      for (ApplicationEntity app : application) {
         int eventidapp = app.getEventId();
         if (eventidapp == eventid) {

            return new ResponseEntity<>("Duplicate application", HttpStatus.CONFLICT);
         }
      }

      if (event.getEventstatus().equals("Completed")) {
         return new ResponseEntity<>("Event closed", HttpStatus.OK);
      }

      // Create application entity
      ApplicationEntity app = new ApplicationEntity();
      app.setNgoid(ngoid);
      app.setEventId(eventid);
      app.setStatus("Applied");

      app.setVolunteer(vol);

      applyrepository.save(app);

      return new ResponseEntity<>("Applied Successfully", HttpStatus.OK);
   }

   public Page<ApplicationEntity> retrieveApplication(
         int eventid, int pageno, int pagesize, String columnNameForSort) {

      Pageable page = PageRequest.of(pageno, pagesize, Sort.by(columnNameForSort).ascending());
      // Page<ApplicationEntity> applications = applyrepository.findByEventId(eventid,
      // page);

      // List<VolunteerEntity> volunteerdetails = applications.getContent()
      // .stream()
      // .map(ApplicationEntity::getVolunteer)
      // .toList();
      return applyrepository.findByEventId(eventid, page);

      // return new PageImpl<>(volunteerdetails, page,
      // applications.getTotalElements());
   }

   public ResponseEntity<String> reviewApplication(int applicationid, String status, StringBuilder task) {

      StringBuilder str = new StringBuilder("No task provided");
      if (task == null)
         task = str;
      Optional<ApplicationEntity> applications = applyrepository.findById(applicationid);
      if (applications.isPresent()) {
         ApplicationEntity apply = applications.get();

         if (status.equalsIgnoreCase("Approved")) {
            apply.setApprovedby(status);
            apply.setAssigntask(task.toString());
            applyrepository.save(apply);
            return new ResponseEntity<>("Application Accepted and Assign task", HttpStatus.OK);

         } else if (status.equalsIgnoreCase("Rejected")) {
            apply.setApprovedby(status);
            applyrepository.save(apply);

            return new ResponseEntity<>("Application Rejected", HttpStatus.NOT_ACCEPTABLE);
         } else {
            apply.setApprovedby(status);
            applyrepository.save(apply);
            return new ResponseEntity<>("Application Pending", HttpStatus.NOT_ACCEPTABLE);

         }
         // apply.setAssigntask("")

      } else {
         return new ResponseEntity<>("application does not exist", HttpStatus.NOT_FOUND);

      }

   }

   public ResponseEntity<?> getapplicationByVolunteer(String email) {

      VolunteerEntity volunteer = volunteerRepository.findByEmail(email);
      int volunteerId = volunteer.getId();
      return new ResponseEntity<>(applyrepository.findApplicationsWithEventName(volunteerId), HttpStatus.OK);

   }

   public ResponseEntity<?> getstatusByVolunteer(String email) {
      VolunteerEntity vol = volunteerRepository.findByEmail(email);
      int volid = vol.getId();

      List<ApplicationEntity> applications = applyrepository.findByVolunteer_Id(volid);

      List<Integer> applyids = new ArrayList<>();
      for (ApplicationEntity app : applications) {
         applyids.add(app.getId());
      }

      for (int id : applyids) {

      }

      return new ResponseEntity<>(HttpStatus.OK);

   }

}
