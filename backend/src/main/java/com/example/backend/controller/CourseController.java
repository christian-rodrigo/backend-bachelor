package com.example.backend.controller;

import com.example.backend.dto.CreateCourseRequest;
import com.example.backend.entity.Course;
import com.example.backend.repository.CourseRepository;
import com.example.backend.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "http://localhost:5173")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<Course> getCourses(@RequestParam(required = false) String keyword) {
        return courseService.searchCourses(keyword);
    }

    @GetMapping("/{id}")
    public Course getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id);
    }

    @PostMapping
    public Course createCourse(@Valid @RequestBody CreateCourseRequest request) {
        return courseService.createCourse(request);
    }


}
