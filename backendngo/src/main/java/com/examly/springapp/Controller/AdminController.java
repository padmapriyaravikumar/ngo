package com.examly.springapp.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.examly.springapp.model.NgoEntity;
import com.examly.springapp.model.VolunteerEntity;
import com.examly.springapp.service.NgoService;
import com.examly.springapp.service.VolunteerService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    NgoService ngoservice;
    @Autowired
    VolunteerService volservice;

    @GetMapping("/getngo")
    public List<NgoEntity> getngo() {
        return ngoservice.getAllNgo();
    }

    @PutMapping("/updateapprovalstatus")
    public ResponseEntity<String> updateApproval(@RequestParam int ngoid, @RequestParam String status) {
        return ngoservice.updateApprovalStatus(ngoid, status);
    }

    @GetMapping("/getVolunteer")
    public List<VolunteerEntity> getvolunteer() {
        return volservice.getAllvolunteer();
    }

    @PutMapping("/updateVolunteerapprovalstatus")
    public ResponseEntity<String> updateApprovalStatus(@RequestParam int volid, @RequestParam String status) {
        return volservice.updateApprovalStatus(volid, status);
    }

}
