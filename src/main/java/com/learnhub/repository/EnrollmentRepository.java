package com.learnhub.repository;

import com.learnhub.model.Enrollment;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
  boolean existsByLearnerIdAndCourseId(Long learnerId, Long courseId);
  List<Enrollment> findByLearnerId(Long learnerId);
  boolean existsByLearnerIdAndCourseIdAndProgress(
    Long learnerId,
    Long courseId,
    int progress
  );
}
