package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Category;
import com.example.demo.entity.Course;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.UserRepository;

@SpringBootTest
@Transactional // Откатывает изменения после каждого теста, чтобы не засорять БД
class CourseIntegrationTest {

    @Autowired
    private CourseRepository courseRepo;
    
    @Autowired
    private UserRepository userRepo;
    
    @Autowired
    private CategoryRepository categoryRepo;

    @Test
    void testCreateAndReadCourse() {
        // 1. Создаем преподавателя
        User teacher = new User();
        teacher.setName("Тестовый Преподаватель");
        teacher.setEmail("test_teacher@example.com");
        teacher.setRole(Role.TEACHER);
        userRepo.save(teacher);

        // 2. Создаем категорию
        Category category = new Category();
        category.setName("Тестовая категория");
        categoryRepo.save(category);

        // 3. Создаем курс
        Course course = new Course();
        course.setTitle("Тестовый курс");
        course.setDescription("Описание теста");
        course.setTeacher(teacher);
        course.setCategory(category);
        
        Course savedCourse = courseRepo.save(course);
        assertNotNull(savedCourse.getId(), "ID курса не должен быть null");

        // 4. Читаем из базы и проверяем
        Course foundCourse = courseRepo.findById(savedCourse.getId()).orElse(null);
        assertNotNull(foundCourse);
        assertEquals("Тестовый курс", foundCourse.getTitle());
        assertEquals("Тестовый Преподаватель", foundCourse.getTeacher().getName());
    }
}