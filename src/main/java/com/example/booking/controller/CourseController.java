package com.example.booking.controller;

import com.example.booking.dto.CreateCourseRequest;
import com.example.booking.entity.Course;
import com.example.booking.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(
            CourseService courseService) {

        this.courseService = courseService;
    }

    @PostMapping
    public Course createCourse(
            @Valid
            @RequestBody CreateCourseRequest request) {

        return courseService.createCourse(
                request);
    }

    @GetMapping
    public List<Course> getCourses() {

        return courseService.getAllCourses();
    }
}