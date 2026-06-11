package com.example.backend.service;

import com.example.backend.dto.CreateCourseRequest;
import com.example.backend.entity.Course;
import com.example.backend.repository.CourseRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAllByOrderByNameAsc();
    }

    public List<Course> searchCourses(String keyword) {
        if(keyword == null || keyword.trim().isEmpty()) {
            return getAllCourses();
        }
        return courseRepository.findByNameContainingIgnoreCaseOrderByNameAsc(keyword.trim());
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));
    }

    public Course createCourse(CreateCourseRequest request) {
        String normalizedName = normalizeCourseName(request.getName());

        if(courseRepository.existsByNameIgnoreCase(normalizedName)){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course already exists"
            );
        }

        Course course = new Course();
        course.setName(normalizedName);
        return courseRepository.save(course);
    }

    private String normalizeCourseName(String name) {
        if(name == null || name.trim().isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Course name is required"
            );
        }
        return name.trim();
    }


}
