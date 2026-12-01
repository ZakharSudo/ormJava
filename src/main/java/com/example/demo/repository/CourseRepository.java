package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByCategoryId(Long categoryId);
    List<Course> findByTeacherId(Long teacherId);

    @Query("select distinct c from Course c " +
            "left join fetch c.modules m " +
            "where c.id = :id")
     Optional<Course> findByIdWithModulesAndLessons(@Param("id") Long id);
}