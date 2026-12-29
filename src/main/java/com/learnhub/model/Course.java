package com.learnhub.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.learnhub.model.Course;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "courses")
public class Course {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Size(max = 150)
  @Column(nullable = false)
  private String title;

  @Size(max = 2000)
  @Column(length = 2000)
  private String description;

  @NotNull
  @Enumerated(EnumType.STRING)
  private CourseLevel level;

  @ManyToOne(optional = false)
  @JoinColumn(name = "category_id")
  private Category category;

  @com.fasterxml.jackson.annotation.JsonProperty(
    access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY
  )
  @ManyToMany
  @JoinTable(
    name = "course_prerequisites",
    joinColumns = @JoinColumn(name = "course_id"),
    inverseJoinColumns = @JoinColumn(name = "prerequisite_id")
  )
  private Set<Course> prerequisites = new HashSet<>();

  @Transient
  private boolean supplied;

  public boolean hasPrerequisitesInput() {
    return supplied;
  }

  // Getters and Setters

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public CourseLevel getLevel() {
    return level;
  }

  public void setLevel(CourseLevel level) {
    this.level = level;
  }

  public Category getCategory() {
    return category;
  }

  public void setCategory(Category category) {
    this.category = category;
  }

  public Set<Course> getPrerequisites() {
    return prerequisites;
  }

  public void setPrerequisites(Set<Course> prerequisites) {
    supplied = true;
    this.prerequisites =
      prerequisites == null ? new HashSet<>() : prerequisites;
  }
}
