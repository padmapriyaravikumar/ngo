package com.examly.springapp;
import com.examly.springapp.SpringappApplication;
import com.examly.springapp.model.VolunteerTask;
import com.examly.springapp.repository.VolunteerTaskRepository;
import com.examly.springapp.service.VolunteerTaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = SpringappApplication.class)
@AutoConfigureMockMvc
public class SpringappApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VolunteerTaskRepository repository;

    @Autowired
    private VolunteerTaskService service;

    @Autowired
    private ObjectMapper objectMapper;

    private VolunteerTask testTask;

    @BeforeEach
    public void setup() {
        repository.deleteAll();
        testTask = new VolunteerTask("Food Distribution", "Help distribute food", "ngo_admin", "Open");
        repository.save(testTask);
    }

    @Test
    public void SpringBoot_ProjectAnalysisAndUMLDiagram_LoadContextBeansCorrectly() {
        assertThat(mockMvc).isNotNull();
        assertThat(service).isNotNull();
        assertThat(repository).isNotNull();
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_PostNewVolunteerTaskReturnsCreatedTask() throws Exception {
        VolunteerTask newTask = new VolunteerTask("Clothes Drive", "Collect clothes for donation", "ngo_admin", "Open");

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clothes Drive"))
                .andExpect(jsonPath("$.status").value("Open"));

        List<VolunteerTask> tasks = repository.findByPostedBy("ngo_admin");
        assertThat(tasks.stream().anyMatch(t -> "Clothes Drive".equals(t.getTitle()))).isTrue();
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_GetAllTasksReturnsList() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Food Distribution"));
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_ApplyToTaskUpdatesStatusAndAssignedTo() throws Exception {
        Long taskId = testTask.getId();

        mockMvc.perform(post("/api/apply/" + taskId)
                        .param("username", "volunteer1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedTo").value("volunteer1"))
                .andExpect(jsonPath("$.status").value("Applied"));

        VolunteerTask updated = repository.findById(taskId).get();
        assertThat(updated.getAssignedTo()).isEqualTo("volunteer1");
        assertThat(updated.getStatus()).isEqualTo("Applied");
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_GetContributionsByVolunteerReturnsAssignedTasks() throws Exception {
        testTask.setAssignedTo("volunteer1");
        testTask.setStatus("Applied");
        repository.save(testTask);

        mockMvc.perform(get("/api/contributions")
                        .param("username", "volunteer1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Food Distribution"))
                .andExpect(jsonPath("$[0].assignedTo").value("volunteer1"));
    }

    @Test
    public void SpringBoot_DatabaseAndSchemaSetup_RepositoryFindByAssignedToReturnsCorrectList() {
        testTask.setAssignedTo("volunteer1");
        repository.save(testTask);

        List<VolunteerTask> tasks = repository.findByAssignedTo("volunteer1");
        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Food Distribution");
    }

    @Test
    public void SpringBoot_ProjectAnalysisAndUMLDiagram_ServiceApplyToTaskUpdatesCorrectly() {
        VolunteerTask appliedTask = service.applyToTask(testTask.getId(), "volunteer123");
        assertThat(appliedTask.getAssignedTo()).isEqualTo("volunteer123");
        assertThat(appliedTask.getStatus()).isEqualTo("Applied");
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_EmptyContributionsReturnsEmptyArray() throws Exception {
        mockMvc.perform(get("/api/contributions")
                        .param("username", "ghost_user"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_TaskJsonStructureValidation() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").isNotEmpty())
                .andExpect(jsonPath("$[0].description").isNotEmpty())
                .andExpect(jsonPath("$[0].postedBy").value("ngo_admin"))
                .andExpect(jsonPath("$[0].status").value("Open"));
    }
    
    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_ApplyToTaskAgainWithDifferentUser() throws Exception {
        Long taskId = testTask.getId();
    
        // First application
        service.applyToTask(taskId, "volunteer1");
    
        // Re-apply with different user
        mockMvc.perform(post("/api/apply/" + taskId)
                .param("username", "volunteer2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedTo").value("volunteer2"))
                .andExpect(jsonPath("$.status").value("Applied"));
    
        VolunteerTask updated = repository.findById(taskId).get();
        assertThat(updated.getAssignedTo()).isEqualTo("volunteer2");
    }
    
}
