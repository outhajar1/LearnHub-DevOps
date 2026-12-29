package com.learnhub.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(
  name = "enrollments",
  uniqueConstraints = @UniqueConstraint(
    columnNames = { "learner_id", "course_id" }
  )
)
public class Enrollment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "learner_id")
  private Learner learner;

  @ManyToOne(optional = false)
  @JoinColumn(name = "course_id")
  private Course course;

  @Min(0)
  @Max(100)
  private int progress = 0;

  @Enumerated(EnumType.STRING)
  private EnrollmentStatus status = EnrollmentStatus.ACTIVE;

  private LocalDate enrolledAt = LocalDate.now();

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Learner getLearner() {
    return learner;
  }

  public void setLearner(Learner learner) {
    this.learner = learner;
  }

  public Course getCourse() {
    return course;
  }

  public void setCourse(Course course) {
    this.course = course;
  }

  public int getProgress() {
    return progress;
  }

  public void setProgress(int progress) {
    this.progress = progress;
    this.status =
      progress == 100 ? EnrollmentStatus.COMPLETED : EnrollmentStatus.ACTIVE;
  }

  public EnrollmentStatus getStatus() {
    return status;
  }

  public void setStatus(EnrollmentStatus status) {
    this.status = status;
  }

  public LocalDate getEnrolledAt() {
    return enrolledAt;
  }

  public void setEnrolledAt(LocalDate enrolledAt) {
    this.enrolledAt = enrolledAt;
  }
}
