package com.examly.springapp.Controller;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.examly.springapp.jwt.JwtUtil;
import com.examly.springapp.model.Events;
import com.examly.springapp.model.VolunteerEntity;
import com.examly.springapp.repository.VolunteerRepository;
import com.examly.springapp.service.EventService;
import com.examly.springapp.service.ProgressService;
import com.examly.springapp.service.VolunteerService;
import com.examly.springapp.service.applicationservice;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/volunteer")
public class VolunteerController {
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public VolunteerController(JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Autowired
    VolunteerService service;
    @Autowired
    EventService serviceevent;
    @Autowired
    applicationservice applyservice;
    @Autowired
    ProgressService progressservice;
    @Autowired
    VolunteerRepository volunteerRepository;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody VolunteerEntity data) {
        return service.volunteerRegister(data);

    }

    @GetMapping("/login")
    public ResponseEntity<?> login(@RequestParam String email, @RequestParam String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));
        if (authentication.isAuthenticated()) {
            return new ResponseEntity<>(jwtUtil.generateToken(email), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Invalid credentitals", HttpStatus.FORBIDDEN);

        }
    }

    @GetMapping("/searchevents")
    public List<Events> search() {
        return serviceevent.searchEvent();
    }

    @GetMapping("/searcheventbylocation")
    public List<Events> searchevent(@RequestParam String location) {
        return serviceevent.searchEventByNgo(location);
    }

    @GetMapping("/searcheventbyname")
    public List<Events> searchEventBy(@RequestParam String ngoname) {
        return serviceevent.searchEventByName(ngoname);
    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @PostMapping("/applyvolunteer")
    public ResponseEntity<String> applyvolunteer(@RequestParam int eventid) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return applyservice.applyEvent(eventid, email);
    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @GetMapping("/getvolunteername")
    public ResponseEntity<?> getname(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        HttpSession session = request.getSession();
        return service.getNameOfVolunteer(email, session);
    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @GetMapping("/getapplicationByvolunteer")
    public ResponseEntity<?> getapplications() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return applyservice.getapplicationByVolunteer(email);
    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @PostMapping("/createprogress")
    public ResponseEntity<String> createprogress(@RequestParam int applicationid, @RequestParam int eventid,
            @RequestParam String description, @RequestParam String taskstatus) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return progressservice.createprogress(eventid, description, taskstatus, email);

    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @PutMapping("/updateprogress")
    public ResponseEntity<String> updateprogress(@RequestParam int progressid, @RequestParam String description,
            @RequestParam String taskstatus) {
        return progressservice.updateprogress(progressid, description, taskstatus);
    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @PutMapping("/profileupdateavailability")
    public ResponseEntity<String> profileupdate(@RequestParam int id, @RequestParam String availability) {
        return service.profileUpdate(id, availability);
    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @PutMapping("/profileupdateskills")
    public ResponseEntity<String> profileskills(@RequestParam int id, @RequestParam String skills) {
        return service.profileUpdateSkills(id, skills);
    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @DeleteMapping("/deletevolunteer")
    public String deleteVolunteer(@RequestParam int volid) {
        return service.deleteData(volid);
    }

    @PreAuthorize("hasRole('VOLUNTEER')")
    @GetMapping("/generatecertificate")
    public ResponseEntity<InputStreamResource> downloadCertificate(@RequestParam int progressid) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        var bis = service.generateCertificate(progressid);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=certificate.pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource((InputStream) bis));
    }

    @Operation(summary = "Create or update progress with optional document")
    @PutMapping(value = "/progress", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> createOrUpdateProgress(
            @RequestParam int applicationid,
            @RequestParam int eventid,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String taskstatus,
            @RequestParam(required = false) MultipartFile documents) throws IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        return progressservice.createOrUpdateProgress(applicationid, eventid, description, taskstatus, documents,
                email);
    }

}
