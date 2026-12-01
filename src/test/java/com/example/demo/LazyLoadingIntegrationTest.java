package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Category;
import com.example.demo.entity.Course;
import com.example.demo.entity.Module;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.UserRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest
class LazyLoadingIntegrationTest {

    @Autowired CourseRepository courseRepo;
    @Autowired UserRepository userRepo;
    @Autowired CategoryRepository categoryRepo;
    @Autowired EntityManager entityManager;

    @Test
    @Transactional

    void testLazyLoadingAndSolution() {
        // 1. Создаем курс с модулями
        User teacher = new User();
        teacher.setName("Lazy Teacher");
        teacher.setEmail("lazy@test.com");
        teacher.setRole(Role.TEACHER);
        userRepo.save(teacher);

        Category cat = new Category();
        cat.setName("Lazy Cat");
        categoryRepo.save(cat);

        Course course = new Course();
        course.setTitle("Lazy Course");
        course.setTeacher(teacher);
        course.setCategory(cat);
        course.setStartDate(LocalDate.now());
        
        Module module = new Module();
        module.setTitle("Module 1");
        module.setCourse(course);
        course.getModules().add(module);
        
        Course savedCourse = courseRepo.save(course);
        
        // Очищаем кэш сессии Hibernate
        entityManager.flush();
        entityManager.clear();

        // 2. Проверяем, что коллекция инициализируется (так как мы внутри @Transactional)
        Course lazyCourse = courseRepo.findById(savedCourse.getId()).orElseThrow();
        assertFalse(lazyCourse.getModules().isEmpty(), "Модули должны загрузиться при обращении");
        
        // 3. Проверяем решение через JOIN FETCH 
        // ВНИМАНИЕ: метод в репозитории должен тянуть ТОЛЬКО модули, без уроков, 
        // чтобы избежать MultipleBagFetchException
        Course fetchedCourse = courseRepo.findByIdWithModulesAndLessons(savedCourse.getId()).orElseThrow();
        assertEquals(1, fetchedCourse.getModules().size());
    }
}