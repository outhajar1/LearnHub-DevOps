package com.learnhub.service;

import com.learnhub.exception.*;
import com.learnhub.model.*;
import com.learnhub.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LearnHubService {

  private final CategoryRepository categories;
  private final CourseRepository courses;
  private final LearnerRepository learners;
  private final EnrollmentRepository enrollments;

  public LearnHubService(
    CategoryRepository c,
    CourseRepository co,
    LearnerRepository l,
    EnrollmentRepository e
  ) {
    categories = c;
    courses = co;
    learners = l;
    enrollments = e;
  }

  public List<Category> categories() {
    return categories.findAll();
  }

  public Category saveCategory(Category x) {
    if (x.getId() != null) category(x.getId());
    return categories.save(x);
  }

  public Category category(Long id) {
    return categories
      .findById(id)
      .orElseThrow(() ->
        new ResourceNotFoundException("Category not found: " + id)
      );
  }

  public void deleteCategory(Long id) {
    categories.delete(category(id));
  }

  public List<Course> courses(
    String title,
    CourseLevel level,
    Long categoryId
  ) {
    if (
      title != null && !title.isBlank()
    ) return courses.findByTitleContainingIgnoreCase(title);
    if (level != null) return courses.findByLevel(level);
    if (categoryId != null) return courses.findByCategoryId(categoryId);
    return courses.findAll();
  }

  public Course course(Long id) {
    return courses
      .findById(id)
      .orElseThrow(() ->
        new ResourceNotFoundException("Course not found: " + id)
      );
  }

  public Course saveCourse(Course x) {
    if (
      x.getCategory() == null || x.getCategory().getId() == null
    ) throw new IllegalArgumentException("A category is required");
    x.setCategory(category(x.getCategory().getId()));
    Course previous = x.getId() == null ? null : course(x.getId());
    if (
      !x.hasPrerequisitesInput() && x.getPrerequisites().isEmpty()
    ) x.setPrerequisites(
      previous == null
        ? new HashSet<>()
        : new HashSet<>(previous.getPrerequisites())
    );
    else {
      Set<Course> ps = new HashSet<>();
      for (Course p : x.getPrerequisites()) {
        if (p == null || p.getId() == null) throw new IllegalArgumentException(
          "Prerequisite id required"
        );
        Course required = course(p.getId());
        if (
          previous != null && dependsOn(required, x.getId(), new HashSet<>())
        ) throw new ConflictException("Circular prerequisite");
        ps.add(required);
      }
      x.setPrerequisites(ps);
    }
    return courses.save(x);
  }

  private boolean dependsOn(Course c, Long id, Set<Long> seen) {
    return (
      id.equals(c.getId()) ||
      (seen.add(c.getId()) &&
        c
          .getPrerequisites()
          .stream()
          .anyMatch(p -> dependsOn(p, id, seen)))
    );
  }

  public void deleteCourse(Long id) {
    courses.delete(course(id));
  }

  public List<Learner> learners() {
    return learners.findAll();
  }

  public Learner saveLearner(Learner x) {
    if (x.getId() != null) {
      learner(x.getId());
      if (
        learners.existsByEmailIgnoreCaseAndIdNot(x.getEmail(), x.getId())
      ) throw new ConflictException("Email already exists");
    }
    if (
      x.getId() == null && learners.existsByEmailIgnoreCase(x.getEmail())
    ) throw new ConflictException("Email already exists");
    return learners.save(x);
  }

  public Learner learner(Long id) {
    return learners
      .findById(id)
      .orElseThrow(() ->
        new ResourceNotFoundException("Learner not found: " + id)
      );
  }

  public void deleteLearner(Long id) {
    learners.delete(learner(id));
  }

  public Enrollment enroll(Long learnerId, Long courseId) {
    Learner l = learner(learnerId);
    Course c = course(courseId);
    if (
      enrollments.existsByLearnerIdAndCourseId(learnerId, courseId)
    ) throw new ConflictException("Learner is already enrolled");
    for (Course p : c.getPrerequisites())
      if (
        !enrollments.existsByLearnerIdAndCourseIdAndProgress(
          learnerId,
          p.getId(),
          100
        )
      ) throw new ConflictException(
        "Missing prerequisite course: " + p.getTitle()
      );
    Enrollment e = new Enrollment();
    e.setLearner(l);
    e.setCourse(c);
    return enrollments.save(e);
  }

  public Enrollment enrollment(Long id) {
    return enrollments
      .findById(id)
      .orElseThrow(() ->
        new ResourceNotFoundException("Enrollment not found: " + id)
      );
  }

  public Enrollment progress(Long id, int value) {
    if (value < 0 || value > 100) throw new IllegalArgumentException(
      "Progress must be between 0 and 100"
    );
    Enrollment e = enrollments
      .findById(id)
      .orElseThrow(() ->
        new ResourceNotFoundException("Enrollment not found: " + id)
      );
    e.setProgress(value);
    return e;
  }

  public List<Enrollment> enrollments(Long learnerId) {
    return learnerId == null
      ? enrollments.findAll()
      : enrollments.findByLearnerId(learnerId);
  }

  public void deleteEnrollment(Long id) {
    Enrollment e = enrollments
      .findById(id)
      .orElseThrow(() ->
        new ResourceNotFoundException("Enrollment not found: " + id)
      );
    enrollments.delete(e);
  }
}
