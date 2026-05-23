package com.examly.springapp.Controller;

import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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

import com.examly.springapp.jwt.JwtUtil;
import com.examly.springapp.model.ApplicationEntity;
import com.examly.springapp.model.NgoEntity;
import com.examly.springapp.model.ProgressEntity;
import com.examly.springapp.model.VolunteerEntity;
import com.examly.springapp.service.NgoService;
import com.examly.springapp.service.ProgressService;
import com.examly.springapp.service.applicationservice;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/ngo")
public class NgoController {
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public NgoController(JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Autowired
    NgoService service;
    @Autowired
    applicationservice appservice;
    @Autowired
    ProgressService progressseervice;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody NgoEntity data) {

        return service.registerNgo(data);
    }

    @GetMapping("/login")
    public ResponseEntity<?> login(@RequestParam String email, @RequestParam String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));
            return ResponseEntity.ok(jwtUtil.generateToken(email));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid credentials");
        }
    }

    @PreAuthorize("hasRole('NGO')")
    @GetMapping("/getapplication")
    public Page<ApplicationEntity> getApplication(
            @RequestParam int eventid,
            @RequestParam int pageno,
            @RequestParam int pagesize,
            @RequestParam String columnNameForSort) {

        return appservice.retrieveApplication(eventid, pageno, pagesize, columnNameForSort);
    }

    @PreAuthorize("hasRole('NGO')")
    @PutMapping("/reviewapplication")
    public ResponseEntity<String> reviewApplication(@RequestParam int applicationid, @RequestParam String status,
            @RequestParam(required = false) StringBuilder task) {
        return appservice.reviewApplication(applicationid, status, task);
    }

    @PreAuthorize("hasRole('NGO')")
    @GetMapping("/getprogress")
    public ResponseEntity<?> getProgressByNgo() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        return progressseervice.getProgressByNgo(email);
    }

    @PreAuthorize("hasRole('NGO')")
    @PutMapping("/verifyprogress")
    public ResponseEntity<String> verifyprogress(@RequestParam int progressid, @RequestParam String status) {
        return progressseervice.verifyProgress(progressid, status);
    }

    @PreAuthorize("hasRole('NGO')")
    @GetMapping("/getngoname")
    public ResponseEntity<?> getNgoname() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return service.getNgoName(email);
    }

}
