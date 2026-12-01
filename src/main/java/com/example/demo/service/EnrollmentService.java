package com.example.demo.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Course;
import com.example.demo.entity.Enrollment;
import com.example.demo.entity.EnrollmentStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepo;
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;

    public EnrollmentService(EnrollmentRepository enrollmentRepo, 
                             UserRepository userRepo, 
                             CourseRepository courseRepo) {
        this.enrollmentRepo = enrollmentRepo;
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
    }

    public Enrollment enroll(Long studentId, Long courseId) {
        // 1. Проверяем, не записан ли уже студент
        if (enrollmentRepo.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new IllegalStateException("Студент уже записан на этот курс");
        }

        // 2. Проверяем, что пользователь существует и он студент
        User student = userRepo.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Студент не найден"));
        if (student.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Пользователь не является студентом");
        }

        // 3. Проверяем, что курс существует
        Course course = courseRepo.findById(courseId)
            .orElseThrow(() -> new EntityNotFoundException("Курс не найден"));

        // 4. Создаем запись
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollDate(LocalDateTime.now());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        
        return enrollmentRepo.save(enrollment);
    }
}