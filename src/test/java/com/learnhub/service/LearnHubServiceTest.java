package com.learnhub.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.learnhub.exception.ConflictException;
import com.learnhub.exception.ResourceNotFoundException;
import com.learnhub.model.Category;
import com.learnhub.model.Course;
import com.learnhub.model.Enrollment;
import com.learnhub.model.EnrollmentStatus;
import com.learnhub.model.Learner;
import com.learnhub.repository.CategoryRepository;
import com.learnhub.repository.CourseRepository;
import com.learnhub.repository.EnrollmentRepository;
import com.learnhub.repository.LearnerRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LearnHubServiceTest {

  @Mock
  private CategoryRepository categories;

  @Mock
  private CourseRepository courses;

  @Mock
  private LearnerRepository learners;

  @Mock
  private EnrollmentRepository enrollments;

  private LearnHubService service;

  @BeforeEach
  void setUp() {
    service = new LearnHubService(categories, courses, learners, enrollments);
  }

  @Test
  void testGetAllCategories() {
    Category category = new Category();

    when(categories.findAll()).thenReturn(List.of(category));

    List<Category> result = service.categories();

    assertEquals(1, result.size());
    assertSame(category, result.get(0));

    verify(categories).findAll();
  }

  @Test
  void testSaveCategory() {
    Category category = new Category();

    when(categories.save(category)).thenReturn(category);

    Category result = service.saveCategory(category);

    assertSame(category, result);

    verify(categories).save(category);
  }

  @Test
  void testGetCategoryById() {
    Category category = new Category();

    when(categories.findById(1L)).thenReturn(Optional.of(category));

    Category result = service.category(1L);

    assertSame(category, result);
  }

  @Test
  void testGetCategoryNotFound() {
    when(categories.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.category(99L));
  }

  @Test
  void testDeleteCategory() {
    Category category = new Category();

    when(categories.findById(1L)).thenReturn(Optional.of(category));

    service.deleteCategory(1L);

    verify(categories).delete(category);
  }

  @Test
  void testGetAllCourses() {
    Course course = new Course();
    course.setTitle("Java Development");

    when(courses.findAll()).thenReturn(List.of(course));

    List<Course> result = service.courses(null, null, null);

    assertEquals(1, result.size());
    assertEquals("Java Development", result.get(0).getTitle());

    verify(courses).findAll();
  }

  @Test
  void testGetCourseById() {
    Course course = new Course();
    course.setId(1L);
    course.setTitle("Spring Boot");

    when(courses.findById(1L)).thenReturn(Optional.of(course));

    Course result = service.course(1L);

    assertEquals(1L, result.getId());
    assertEquals("Spring Boot", result.getTitle());
  }

  @Test
  void testGetCourseNotFound() {
    when(courses.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.course(99L));
  }

  @Test
  void testSaveCourse() {
    Category category = new Category();
    category.setId(1L);

    Course course = new Course();
    course.setTitle("Java Development");
    course.setCategory(category);

    when(categories.findById(1L)).thenReturn(Optional.of(category));

    when(courses.save(course)).thenReturn(course);

    Course result = service.saveCourse(course);

    assertNotNull(result);
    assertEquals("Java Development", result.getTitle());
    assertSame(category, result.getCategory());

    verify(categories).findById(1L);
    verify(courses).save(course);
  }

  @Test
  void testGetAllLearners() {
    Learner learner = new Learner();
    learner.setFullName("Hajar");
    learner.setEmail("hajar@test.com");

    when(learners.findAll()).thenReturn(List.of(learner));

    List<Learner> result = service.learners();

    assertEquals(1, result.size());
    assertEquals("Hajar", result.get(0).getFullName());

    verify(learners).findAll();
  }

  @Test
  void testGetLearnerById() {
    Learner learner = new Learner();
    learner.setId(1L);
    learner.setFullName("Hajar");
    learner.setEmail("hajar@test.com");

    when(learners.findById(1L)).thenReturn(Optional.of(learner));

    Learner result = service.learner(1L);

    assertEquals(1L, result.getId());
    assertEquals("Hajar", result.getFullName());
  }

  @Test
  void testGetLearnerNotFound() {
    when(learners.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.learner(99L));
  }

  @Test
  void testSaveLearner() {
    Learner learner = new Learner();
    learner.setFullName("Hajar");
    learner.setEmail("hajar@test.com");

    when(learners.existsByEmailIgnoreCase("hajar@test.com")).thenReturn(false);

    when(learners.save(learner)).thenReturn(learner);

    Learner result = service.saveLearner(learner);

    assertNotNull(result);
    assertEquals("Hajar", result.getFullName());
    assertEquals("hajar@test.com", result.getEmail());

    verify(learners).save(learner);
  }

  @Test
  void testSaveLearnerWithExistingEmail() {
    Learner learner = new Learner();
    learner.setFullName("Hajar");
    learner.setEmail("hajar@test.com");

    when(learners.existsByEmailIgnoreCase("hajar@test.com")).thenReturn(true);

    assertThrows(ConflictException.class, () -> service.saveLearner(learner));

    verify(learners, never()).save(any(Learner.class));
  }

  @Test
  void testGetAllEnrollments() {
    Enrollment enrollment = new Enrollment();

    when(enrollments.findAll()).thenReturn(List.of(enrollment));

    List<Enrollment> result = service.enrollments(null);

    assertEquals(1, result.size());
    assertSame(enrollment, result.get(0));

    verify(enrollments).findAll();
  }

  @Test
  void testGetEnrollmentsByLearner() {
    Enrollment enrollment = new Enrollment();

    when(enrollments.findByLearnerId(1L)).thenReturn(List.of(enrollment));

    List<Enrollment> result = service.enrollments(1L);

    assertEquals(1, result.size());
    assertSame(enrollment, result.get(0));

    verify(enrollments).findByLearnerId(1L);
  }

  @Test
  void testEnrollLearnerInCourse() {
    Learner learner = new Learner();
    learner.setId(1L);

    Course course = new Course();
    course.setId(2L);

    when(learners.findById(1L)).thenReturn(Optional.of(learner));

    when(courses.findById(2L)).thenReturn(Optional.of(course));

    when(enrollments.existsByLearnerIdAndCourseId(1L, 2L)).thenReturn(false);

    when(enrollments.save(any(Enrollment.class))).thenAnswer(invocation ->
      invocation.getArgument(0)
    );

    Enrollment result = service.enroll(1L, 2L);

    assertNotNull(result);
    assertSame(learner, result.getLearner());
    assertSame(course, result.getCourse());
    assertEquals(0, result.getProgress());

    verify(enrollments).save(any(Enrollment.class));
  }

  @Test
  void testDuplicateEnrollment() {
    Learner learner = new Learner();
    learner.setId(1L);

    Course course = new Course();
    course.setId(2L);

    when(learners.findById(1L)).thenReturn(Optional.of(learner));

    when(courses.findById(2L)).thenReturn(Optional.of(course));

    when(enrollments.existsByLearnerIdAndCourseId(1L, 2L)).thenReturn(true);

    assertThrows(ConflictException.class, () -> service.enroll(1L, 2L));

    verify(enrollments, never()).save(any(Enrollment.class));
  }

  @Test
  void testUpdateProgress() {
    Enrollment enrollment = new Enrollment();
    enrollment.setId(1L);

    when(enrollments.findById(1L)).thenReturn(Optional.of(enrollment));

    Enrollment result = service.progress(1L, 50);

    assertEquals(50, result.getProgress());
    assertEquals(EnrollmentStatus.ACTIVE, result.getStatus());
  }

  @Test
  void testInvalidProgress() {
    assertThrows(IllegalArgumentException.class, () ->
      service.progress(1L, 120)
    );

    assertThrows(IllegalArgumentException.class, () ->
      service.progress(1L, -10)
    );

    verify(enrollments, never()).findById(anyLong());
  }

  @Test
  void testDeleteEnrollment() {
    Enrollment enrollment = new Enrollment();

    when(enrollments.findById(1L)).thenReturn(Optional.of(enrollment));

    service.deleteEnrollment(1L);

    verify(enrollments).delete(enrollment);
  }
}
