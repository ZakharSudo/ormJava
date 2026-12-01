package com.example.demo.web;

import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Enrollment;
import com.example.demo.service.EnrollmentService;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    // DTO для ответа
    public record EnrollmentResponse(Long id, Long studentId, String studentName, 
                                     Long courseId, String courseTitle, 
                                     String status, LocalDateTime enrollDate) {}

    // Записать студента на курс (POST)
    @PostMapping("/student/{studentId}/course/{courseId}")
    public EnrollmentResponse enroll(@PathVariable Long studentId, @PathVariable Long courseId) {
        Enrollment enrollment = enrollmentService.enroll(studentId, courseId);
        
        return new EnrollmentResponse(
            enrollment.getId(),
            enrollment.getStudent().getId(),
            enrollment.getStudent().getName(),
            enrollment.getCourse().getId(),
            enrollment.getCourse().getTitle(),
            enrollment.getStatus().name(),
            enrollment.getEnrollDate()
        );
    }
}