package com.examly.springapp.model;


import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.Data;
@Entity
@Data
@Table(name="events")
public class Events {
     @Id
     @GeneratedValue(strategy=GenerationType.IDENTITY)
	private int id;
   
     @Column(name="title")
	private String title;
     @Column(name="description")
	private String description;
     @Column(name="startdate")
	private LocalDate startdate;
     @Column(name= "enddate")
	private LocalDate enddate;
     @Column(name="eventstatus")
	private String eventstatus;
     @Column(name="location")
	private String location;
     @ManyToOne
     @JoinColumn(name="ngoid")
     @JsonBackReference
    private NgoEntity ngoentity;
    
}
