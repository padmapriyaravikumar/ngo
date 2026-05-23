package com.examly.springapp.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.examly.springapp.model.NgoEntity;
import com.examly.springapp.model.VolunteerEntity;
import com.examly.springapp.repository.NgoRepository;
import com.examly.springapp.repository.VolunteerRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final NgoRepository ngoRepository;
    private final VolunteerRepository volunteerRepository;

    public CustomUserDetailsService(NgoRepository ngoRepository, VolunteerRepository volunteerRepository) {
        this.ngoRepository = ngoRepository;
        this.volunteerRepository = volunteerRepository;

    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        NgoEntity ngo = ngoRepository.findByEmail(email);
        if (ngo != null) {
            return org.springframework.security.core.userdetails.User
                    .withUsername(ngo.getEmail())
                    .password(ngo.getPassword())
                    .roles("NGO")
                    .build();
        }

        VolunteerEntity volunteer = volunteerRepository.findByEmail(email);
        if (volunteer != null) {
            return org.springframework.security.core.userdetails.User
                    .withUsername(volunteer.getEmail())
                    .password(volunteer.getPassword())
                    .roles("VOLUNTEER")
                    .build();
        }

        throw new UsernameNotFoundException("User not found: " + email);
    }
}