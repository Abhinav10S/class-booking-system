package com.booking.system.service.impl;

import com.booking.system.dto.request.CreateCourseRequest;
import com.booking.system.dto.response.CourseResponse;
import com.booking.system.entity.Course;
import com.booking.system.repository.CourseRepository;
import com.booking.system.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {
        Course course = Course.builder()
                .title(request.title())
                .description(request.description())
                .build();
        return CourseResponse.of(courseRepository.save(course));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(CourseResponse::of)
                .toList();
    }
}
