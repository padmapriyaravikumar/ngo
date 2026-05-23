package com.examly.springapp.service;

import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.examly.springapp.model.NgoEntity;
import com.examly.springapp.repository.NgoRepository;

@Service
public class NgoService {
    @Autowired
    NgoRepository repository;

    public ResponseEntity<String> registerNgo(NgoEntity data) {
        if (repository.existsByEmail(data.getEmail())) {
            return new ResponseEntity<>("User already exists", HttpStatus.CONFLICT);
        } else {
            repository.save(data);
            return new ResponseEntity<>("Register Successfully", HttpStatus.OK);
        }
    }

    public ResponseEntity<Boolean> loginNgo(String email, String password, HttpSession session) {
        if (repository.existsByEmail(email)) {
            NgoEntity obj = repository.findByEmail(email);
            if (password.equals(obj.getPassword())) {
                session.setAttribute("ngoId", obj.getId());
                return new ResponseEntity<>(true, HttpStatus.OK);
            } else
                return new ResponseEntity<>(false, HttpStatus.UNAUTHORIZED);
        } else {
            return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
        }
    }

    public List<NgoEntity> getAllNgo() {
        return repository.findAll();
    }

    public ResponseEntity<String> updateApprovalStatus(int ngoid, String status) {
        Optional<NgoEntity> ngos = repository.findById(ngoid);
        if (ngos.isPresent()) {
            NgoEntity ngo = ngos.get();
            ngo.setApprovalstatus(status);
            if (status.equalsIgnoreCase("Approved")) {
                repository.save(ngo);
                return new ResponseEntity<>("Approved succesfully", HttpStatus.OK);
            } else if (status.equalsIgnoreCase("Rejected")) {
                repository.save(ngo);
                return new ResponseEntity<>("Ngo rejected", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("operation is incorrect", HttpStatus.OK);
            }

        } else
            return new ResponseEntity<>("NGO does not exist", HttpStatus.NOT_FOUND);
    }

    public ResponseEntity<?> getNgoName(String email) {
        NgoEntity en=repository.findByEmail(email);
        return new ResponseEntity<>(en.getName(),HttpStatus.OK);
    }
}
