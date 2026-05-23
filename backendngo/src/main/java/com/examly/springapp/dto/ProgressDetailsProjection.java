package com.examly.springapp.dto;

public interface ProgressDetailsProjection {
    Integer getProgressid();

    String getEventName();

    String getVolunteerName();

    byte[] getDocuments();

    String getTaskStatus();

    String getDescription();

    String getNgoVerification();
}
