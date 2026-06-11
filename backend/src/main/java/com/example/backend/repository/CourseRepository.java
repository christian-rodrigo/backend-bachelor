package com.example.backend.repository;

import com.example.backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByName(String courseName);

    Optional<Course> findByNameIgnoreCase(String courseName);

    boolean existsByNameIgnoreCase(String name);

    List<Course> findByNameContainingIgnoreCaseOrderByNameAsc(String keyword);

    List<Course> findAllByOrderByNameAsc();
}
