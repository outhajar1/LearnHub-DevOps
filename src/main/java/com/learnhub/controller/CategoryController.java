package com.learnhub.controller;

import com.learnhub.model.Category;
import com.learnhub.service.LearnHubService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

  private final LearnHubService s;

  public CategoryController(LearnHubService s) {
    this.s = s;
  }

  @GetMapping
  public List<Category> all() {
    return s.categories();
  }

  @PostMapping
  public Category create(@Valid @RequestBody Category x) {
    x.setId(null);
    return s.saveCategory(x);
  }

  @GetMapping("/{id}")
  public Category get(@PathVariable Long id) {
    return s.category(id);
  }

  @PutMapping("/{id}")
  public Category update(
    @PathVariable Long id,
    @Valid @RequestBody Category x
  ) {
    x.setId(id);
    return s.saveCategory(x);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    s.deleteCategory(id);
  }
}
