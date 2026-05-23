package com.examly.springapp.model;

import java.util.ArrayList;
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

import lombok.Data;

@Entity
@Data
@Table(name = "ngo")
public class NgoEntity {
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
	@Column(name = "domain")
	private String domain;
	@Column(name = "registrationnumber")
	private String registrationnumber;
	@Column(name = "city")
	private String city;
	@Column(name = "address")
	private String address;
	@Column(name = "year_established")
	private Integer yearEstablished;
	@Column(name = "description")
	private String description;
	@Column(name = "approvalstatus")
	private String approvalstatus;
	@JsonBackReference
	@OneToMany(mappedBy = "ngoentity", cascade = CascadeType.ALL)
	private List<Events> list = new ArrayList<>();

}
