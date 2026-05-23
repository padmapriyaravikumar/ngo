package com.examly.springapp.model;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

// import jakarta.persistence.Column;
// import jakarta.persistence.Entity;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.Id;
// import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "volunteer")
public class VolunteerEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "name")
	private String name;
	@Column(name = "email")
	private String email;
	@Column(name = "password")
	private String password;
	@Column(name = "contact")
	private String contact;
	@Column(name = "dateofbirth")
	private LocalDate dateofbirth;
	@Column(name = "skills")
	private String skills;
	@Column(name = "availability") // weekend or weekdays
	private String availability;
	@Column(name = "gender")
	private String gender;
	@Column(name = "approvalstatus")
	private String approvalstatus;
	@JsonBackReference
	@OneToMany(mappedBy = "volunteer", cascade = CascadeType.ALL)
	private List<ApplicationEntity> applications;

}
