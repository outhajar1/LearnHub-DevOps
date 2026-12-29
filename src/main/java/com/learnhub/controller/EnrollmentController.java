package com.learnhub.controller;

import com.learnhub.model.Enrollment;
import com.learnhub.service.LearnHubService;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

  private final LearnHubService s;

  public EnrollmentController(LearnHubService s) {
    this.s = s;
  }

  @GetMapping
  public List<Enrollment> all(@RequestParam(required = false) Long learnerId) {
    return s.enrollments(learnerId);
  }

  @GetMapping("/{id}")
  public Enrollment get(@PathVariable Long id) {
    return s.enrollment(id);
  }

  @PostMapping
  public Enrollment enroll(
    @RequestParam Long learnerId,
    @RequestParam Long courseId
  ) {
    return s.enroll(learnerId, courseId);
  }

  @PatchMapping("/{id}/progress")
  public Enrollment progress(
    @PathVariable Long id,
    @RequestParam @Min(0) @Max(100) int value
  ) {
    return s.progress(id, value);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    s.deleteEnrollment(id);
  }
}
