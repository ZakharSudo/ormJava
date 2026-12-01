package com.example.demo.web;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Course;
import com.example.demo.entity.Module;
import com.example.demo.service.CourseService;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    public record CreateCourseRequest(String title, String description, Long teacherId, String categoryName) {}
    public record CreateModuleRequest(String title, int orderIndex) {}
    
    // DTO для ответа
    public record CourseResponse(Long id, String title, String description, String categoryName, String teacherName) {}
    public record ModuleResponse(Long id, String title, int orderIndex, Long courseId) {}

    @PostMapping
    public CourseResponse createCourse(@RequestBody CreateCourseRequest req) {
        Course course = courseService.createCourse(req.title(), req.description(), req.teacherId(), req.categoryName());
        return new CourseResponse(
            course.getId(), 
            course.getTitle(), 
            course.getDescription(), 
            course.getCategory().getName(), 
            course.getTeacher().getName()
        );
    }

    @PostMapping("/{courseId}/modules")
    public ModuleResponse addModule(@PathVariable Long courseId, @RequestBody CreateModuleRequest req) {
        Module module = courseService.addModule(courseId, req.title(), req.orderIndex());
        return new ModuleResponse(module.getId(), module.getTitle(), module.getOrderIndex(), module.getCourse().getId());
    }
}