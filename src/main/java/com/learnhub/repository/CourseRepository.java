package com.learnhub.repository;

import com.learnhub.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
  List<Course> findByTitleContainingIgnoreCase(String title);
  List<Course> findByLevel(CourseLevel level);
  List<Course> findByCategoryId(Long categoryId);
}
