package com.learnhub.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.learnhub.model.Category;
import com.learnhub.service.LearnHubService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private LearnHubService service;

  @Test
  void testGetAllCategories() throws Exception {
    when(service.categories()).thenReturn(List.of());

    mockMvc
      .perform(get("/api/categories"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(0));

    verify(service).categories();
  }

  @Test
  void testGetCategoryById() throws Exception {
    Category category = new Category();
    category.setId(1L);
    category.setName("Development");

    when(service.category(1L)).thenReturn(category);

    mockMvc
      .perform(get("/api/categories/1"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.name").value("Development"));

    verify(service).category(1L);
  }

  @Test
  void testCreateCategory() throws Exception {
    Category category = new Category();
    category.setId(1L);
    category.setName("Development");

    when(service.saveCategory(any(Category.class))).thenReturn(category);

    String json = """
    {
        "name": "Development",
        "description": "Software development courses"
    }
    """;

    mockMvc
      .perform(
        post("/api/categories")
          .contentType(MediaType.APPLICATION_JSON)
          .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.name").value("Development"));

    verify(service).saveCategory(any(Category.class));
  }

  @Test
  void testUpdateCategory() throws Exception {
    Category category = new Category();
    category.setId(1L);
    category.setName("Updated Development");

    when(service.saveCategory(any(Category.class))).thenReturn(category);

    String json = """
    {
        "name": "Updated Development",
        "description": "Updated description"
    }
    """;

    mockMvc
      .perform(
        put("/api/categories/1")
          .contentType(MediaType.APPLICATION_JSON)
          .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1))
      .andExpect(jsonPath("$.name").value("Updated Development"));

    verify(service).saveCategory(argThat(c -> c.getId().equals(1L)));
  }

  @Test
  void testDeleteCategory() throws Exception {
    doNothing().when(service).deleteCategory(1L);

    mockMvc.perform(delete("/api/categories/1")).andExpect(status().isOk());

    verify(service).deleteCategory(1L);
  }
}
