package com.examly.springapp.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

import lombok.Data;

@Entity
@Data
@Table(name = "progress")
public class ProgressEntity {
     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private int id;
     @Column(name = "applicationid")
     private int applicationid;
     @Column(name = "ngoid")
     private int ngoid;
     @Column(name = "volunteer_id")
     private int volunteerid;
     @Column(name = "eventid")
     private int eventid;
     @Column(name = "taskstatus")
     private String taskstatus;

     @Column(name = "description")
     private String description;
     @Lob
     @Column(name = "documents")
     private byte[] documents;
     @CreationTimestamp
     @Column(name = "updatedDate")
     private LocalDateTime updateDate;
     @Column(name = "ngoverfication")
     private String ngoverification;

}
