package com.learnhub.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.learnhub.model.Course;
import com.learnhub.model.CourseLevel;
import com.learnhub.service.LearnHubService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private LearnHubService service;

  @Test
  void testGetAllCourses() throws Exception {
    when(service.courses(null, null, null)).thenReturn(List.of());

    mockMvc
      .perform(get("/api/courses"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(0));

    verify(service).courses(null, null, null);
  }

  @Test
  void testGetCourseById() throws Exception {
    Course course = new Course();
    course.setId(1L);
    course.setTitle("Java Development");
    course.setLevel(CourseLevel.BEGINNER);

    when(service.course(1L)).thenReturn(course);

    mockMvc
      .perform(get("/api/courses/1"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.title").value("Java Development"))
      .andExpect(jsonPath("$.level").value("BEGINNER"));

    verify(service).course(1L);
  }

  @Test
  void testCreateCourse() throws Exception {
    Course course = new Course();
    course.setId(1L);
    course.setTitle("Java Development");
    course.setLevel(CourseLevel.BEGINNER);

    when(service.saveCourse(any(Course.class))).thenReturn(course);

    String json = """
    {
        "title": "Java Development",
        "description": "Learn Java",
        "level": "BEGINNER",
        "category": {
            "id": 1
        }
    }
    """;

    mockMvc
      .perform(
        post("/api/courses")
          .contentType(MediaType.APPLICATION_JSON)
          .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.title").value("Java Development"));

    verify(service).saveCourse(any(Course.class));
  }

  @Test
  void testUpdateCourse() throws Exception {
    Course course = new Course();
    course.setId(1L);
    course.setTitle("Updated Java");
    course.setLevel(CourseLevel.INTERMEDIATE);

    when(service.saveCourse(any(Course.class))).thenReturn(course);

    String json = """
    {
        "title": "Updated Java",
        "description": "Updated description",
        "level": "INTERMEDIATE",
        "category": {
            "id": 1
        }
    }
    """;

    mockMvc
      .perform(
        put("/api/courses/1")
          .contentType(MediaType.APPLICATION_JSON)
          .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.title").value("Updated Java"));

    verify(service).saveCourse(argThat(c -> c.getId().equals(1L)));
  }

  @Test
  void testDeleteCourse() throws Exception {
    doNothing().when(service).deleteCourse(1L);

    mockMvc.perform(delete("/api/courses/1")).andExpect(status().isOk());

    verify(service).deleteCourse(1L);
  }
}
