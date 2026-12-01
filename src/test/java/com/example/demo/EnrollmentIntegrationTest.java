package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Category;
import com.example.demo.entity.Course;
import com.example.demo.entity.Enrollment;
import com.example.demo.entity.EnrollmentStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.UserRepository;

@SpringBootTest
@Transactional
class EnrollmentIntegrationTest {

    @Autowired EnrollmentRepository enrollmentRepo;
    @Autowired UserRepository userRepo;
    @Autowired CourseRepository courseRepo;
    @Autowired CategoryRepository categoryRepo;

    @Test
    void testStudentEnrollment() {
        // Подготовка данных
        User student = new User();
        student.setName("Студент Тест");
        student.setEmail("student_test@example.com");
        student.setRole(Role.STUDENT);
        userRepo.save(student);

        User teacher = new User();
        teacher.setName("Учитель Тест");
        teacher.setEmail("teacher_test@example.com");
        teacher.setRole(Role.TEACHER);
        userRepo.save(teacher);

        Category cat = new Category();
        cat.setName("Категория для зачисления");
        categoryRepo.save(cat);

        Course course = new Course();
        course.setTitle("Курс для зачисления");
        course.setTeacher(teacher);
        course.setCategory(cat);
        course.setStartDate(LocalDate.now());
        courseRepo.save(course);

        // Зачисляем
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollDate(LocalDateTime.now());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollmentRepo.save(enrollment);

        // Проверяем, что запись создалась
        boolean exists = enrollmentRepo.existsByStudentIdAndCourseId(student.getId(), course.getId());
        assertTrue(exists, "Студент должен быть записан на курс");
    }
}