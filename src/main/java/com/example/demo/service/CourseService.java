package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Category;
import com.example.demo.entity.Course;
import com.example.demo.entity.Module;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.ModuleRepository;
import com.example.demo.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class CourseService {

    private final CourseRepository courseRepo;
    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;
    private final ModuleRepository moduleRepo;

    public CourseService(CourseRepository courseRepo, UserRepository userRepo, CategoryRepository categoryRepo, ModuleRepository moduleRepo) {
        this.courseRepo = courseRepo;
        this.userRepo = userRepo;
        this.categoryRepo = categoryRepo;
        this.moduleRepo = moduleRepo;
    }

    public Course createCourse(String title, String description, Long teacherId, String categoryName) {
        User teacher = userRepo.findById(teacherId)
            .orElseThrow(() -> new EntityNotFoundException("Teacher not found"));
        if (teacher.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException("User is not a teacher");
        }

        Category category = categoryRepo.findByName(categoryName)
            .orElseGet(() -> categoryRepo.save(new Category(categoryName)));

        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setTeacher(teacher);
        course.setCategory(category);
        return courseRepo.save(course);
    }

    public Module addModule(Long courseId, String title, int orderIndex) {
        Course course = courseRepo.findById(courseId)
            .orElseThrow(() -> new EntityNotFoundException("Course not found"));
        
        Module module = new Module();
        module.setTitle(title);
        module.setOrderIndex(orderIndex);
        module.setCourse(course);
        
        // Сохраняем сам модуль, чтобы Hibernate выдал ему ID
        return moduleRepo.save(module); 
    }
    
    @Transactional(readOnly = true)
    public Course getCourseWithStructure(Long id) {
        return courseRepo.findByIdWithModulesAndLessons(id)
            .orElseThrow(() -> new EntityNotFoundException("Course not found"));
    }
}