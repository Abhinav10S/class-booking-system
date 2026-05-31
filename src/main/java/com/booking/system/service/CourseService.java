package com.booking.system.service;

import com.booking.system.dto.request.CreateCourseRequest;
import com.booking.system.dto.response.CourseResponse;

import java.util.List;

public interface CourseService {
    CourseResponse createCourse(CreateCourseRequest request);
    List<CourseResponse> getAllCourses();
}
