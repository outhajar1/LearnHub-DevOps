package com.learnhub.controller;

import com.learnhub.model.*;
import com.learnhub.service.LearnHubService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

  private final LearnHubService s;

  public CourseController(LearnHubService s) {
    this.s = s;
  }

  @GetMapping
  public List<Course> all(
    @RequestParam(required = false) String title,
    @RequestParam(required = false) CourseLevel level,
    @RequestParam(required = false) Long categoryId
  ) {
    return s.courses(title, level, categoryId);
  }

  @PostMapping
  public Course create(@Valid @RequestBody Course x) {
    x.setId(null);
    return s.saveCourse(x);
  }

  @GetMapping("/{id}")
  public Course get(@PathVariable Long id) {
    return s.course(id);
  }

  @PutMapping("/{id}")
  public Course update(@PathVariable Long id, @Valid @RequestBody Course x) {
    x.setId(id);
    return s.saveCourse(x);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    s.deleteCourse(id);
  }
}
