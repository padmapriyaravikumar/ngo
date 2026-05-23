package com.examly.springapp.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Entity
@Data

@Table(name = "applicationvolunteer")
public class ApplicationEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	// @Column(name="volunteerId")
	// private int volunteerId;
	@Column(name = "event_id")
	private int eventId;
	@Column(name = "status")
	private String status;
	@Column(name = "ngoid")
	private int ngoid;
	@Column(name = "assigntask")
	private String assigntask;
	@Column(name = "approvedby")
	private String approvedby;
	@ManyToOne
	@JoinColumn(name = "volunteerId")

	@JsonIgnoreProperties("applications")
	private VolunteerEntity volunteer;

}
