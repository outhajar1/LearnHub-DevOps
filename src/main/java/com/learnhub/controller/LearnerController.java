package com.learnhub.controller;

import com.learnhub.model.Learner;
import com.learnhub.service.LearnHubService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/learners")
public class LearnerController {

  private final LearnHubService s;

  public LearnerController(LearnHubService s) {
    this.s = s;
  }

  @GetMapping
  public List<Learner> all() {
    return s.learners();
  }

  @PostMapping
  public Learner create(@Valid @RequestBody Learner x) {
    x.setId(null);
    return s.saveLearner(x);
  }

  @GetMapping("/{id}")
  public Learner get(@PathVariable Long id) {
    return s.learner(id);
  }

  @PutMapping("/{id}")
  public Learner update(@PathVariable Long id, @Valid @RequestBody Learner x) {
    x.setId(id);
    return s.saveLearner(x);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    s.deleteLearner(id);
  }
}
