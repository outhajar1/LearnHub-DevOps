package com.learnhub.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.learnhub.model.Enrollment;
import com.learnhub.service.LearnHubService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EnrollmentController.class)
class EnrollmentControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private LearnHubService service;

  @Test
  void testGetAllEnrollments() throws Exception {
    when(service.enrollments(null)).thenReturn(List.of());

    mockMvc
      .perform(get("/api/enrollments"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(0));

    verify(service).enrollments(null);
  }

  @Test
  void testGetEnrollmentsByLearner() throws Exception {
    when(service.enrollments(1L)).thenReturn(List.of());

    mockMvc
      .perform(get("/api/enrollments").param("learnerId", "1"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(0));

    verify(service).enrollments(1L);
  }

  @Test
  void testEnrollLearner() throws Exception {
    Enrollment enrollment = new Enrollment();
    enrollment.setId(1L);

    when(service.enroll(1L, 2L)).thenReturn(enrollment);

    mockMvc
      .perform(
        post("/api/enrollments").param("learnerId", "1").param("courseId", "2")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1));

    verify(service).enroll(1L, 2L);
  }

  @Test
  void testUpdateProgress() throws Exception {
    Enrollment enrollment = new Enrollment();
    enrollment.setId(1L);
    enrollment.setProgress(50);

    when(service.progress(1L, 50)).thenReturn(enrollment);

    mockMvc
      .perform(patch("/api/enrollments/1/progress").param("value", "50"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.progress").value(50));

    verify(service).progress(1L, 50);
  }

  @Test
  void testDeleteEnrollment() throws Exception {
    doNothing().when(service).deleteEnrollment(1L);

    mockMvc.perform(delete("/api/enrollments/1")).andExpect(status().isOk());

    verify(service).deleteEnrollment(1L);
  }
}
