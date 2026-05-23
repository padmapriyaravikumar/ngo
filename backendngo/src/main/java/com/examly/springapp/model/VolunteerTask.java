package com.examly.springapp.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "VolunteerTask")
public class VolunteerTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "title")
    private String title;
    @Column(name = "description")
    private String description;
    @Column(name = "status")
    private String status;
    @Column(name = "postedBy")
    private String postedBy;
    @Column(name = "assignedTo")
    private String assignedTo;

    public VolunteerTask(String title, String description, String postedBy, String status) {
        this.title = title;
        this.description = description;
        this.postedBy = postedBy;
        this.status = status;
    }

}
