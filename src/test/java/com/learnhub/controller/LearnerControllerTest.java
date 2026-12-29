package com.learnhub.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.learnhub.model.Learner;
import com.learnhub.service.LearnHubService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LearnerController.class)
class LearnerControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private LearnHubService service;

  @Test
  void testGetAllLearners() throws Exception {
    when(service.learners()).thenReturn(List.of());

    mockMvc
      .perform(get("/api/learners"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(0));

    verify(service).learners();
  }

  @Test
  void testGetLearnerById() throws Exception {
    Learner learner = new Learner();
    learner.setId(1L);
    learner.setFullName("Hajar");
    learner.setEmail("hajar@test.com");

    when(service.learner(1L)).thenReturn(learner);

    mockMvc
      .perform(get("/api/learners/1"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.fullName").value("Hajar"))
      .andExpect(jsonPath("$.email").value("hajar@test.com"));

    verify(service).learner(1L);
  }

  @Test
  void testCreateLearner() throws Exception {
    Learner learner = new Learner();
    learner.setId(1L);
    learner.setFullName("Hajar");
    learner.setEmail("hajar@test.com");

    when(service.saveLearner(any(Learner.class))).thenReturn(learner);

    String json = """
    {
        "fullName": "Hajar",
        "email": "hajar@test.com",
        "points": 0
    }
    """;

    mockMvc
      .perform(
        post("/api/learners")
          .contentType(MediaType.APPLICATION_JSON)
          .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.fullName").value("Hajar"))
      .andExpect(jsonPath("$.email").value("hajar@test.com"));

    verify(service).saveLearner(any(Learner.class));
  }

  @Test
  void testUpdateLearner() throws Exception {
    Learner learner = new Learner();
    learner.setId(1L);
    learner.setFullName("Hajar Updated");
    learner.setEmail("hajar@test.com");

    when(service.saveLearner(any(Learner.class))).thenReturn(learner);

    String json = """
    {
        "fullName": "Hajar Updated",
        "email": "hajar@test.com",
        "points": 10
    }
    """;

    mockMvc
      .perform(
        put("/api/learners/1")
          .contentType(MediaType.APPLICATION_JSON)
          .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.fullName").value("Hajar Updated"));

    verify(service).saveLearner(argThat(l -> l.getId().equals(1L)));
  }

  @Test
  void testDeleteLearner() throws Exception {
    doNothing().when(service).deleteLearner(1L);

    mockMvc.perform(delete("/api/learners/1")).andExpect(status().isOk());

    verify(service).deleteLearner(1L);
  }
}
