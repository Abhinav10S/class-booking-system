package com.booking.system.controller;

import com.booking.system.dto.request.CreateCourseRequest;
import com.booking.system.dto.response.ApiResponse;
import com.booking.system.dto.response.CourseResponse;
import com.booking.system.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/courses")
@RequiredArgsConstructor
@Tag(name = "Course APIs", description = "APIs to manage course catalog")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @Operation(summary = "Create a new course", description = "Adds a new course to the catalog (e.g., Python Coding, Art Drawing).")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @Valid @RequestBody CreateCourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(courseService.createCourse(request), "Course created"));
    }

    @GetMapping
    @Operation(summary = "List all courses", description = "Returns all available courses in the catalog.")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getAllCourses() {
        return ResponseEntity.ok(ApiResponse.success(courseService.getAllCourses()));
    }
}
