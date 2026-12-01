package com.example.demo.config;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demo.entity.AnswerOption;
import com.example.demo.entity.Assignment;
import com.example.demo.entity.Category;
import com.example.demo.entity.Course;
import com.example.demo.entity.Lesson;
import com.example.demo.entity.Module;
import com.example.demo.entity.Question;
import com.example.demo.entity.QuestionType;
import com.example.demo.entity.Quiz;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.AssignmentRepository;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.LessonRepository;
import com.example.demo.repository.ModuleRepository;
import com.example.demo.repository.QuizRepository;
import com.example.demo.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            UserRepository userRepo,
            CategoryRepository categoryRepo,
            CourseRepository courseRepo,
            ModuleRepository moduleRepo,
            LessonRepository lessonRepo,
            AssignmentRepository assignmentRepo,
            QuizRepository quizRepo) {
        
        return args -> {
            // 1. Пользователи
            if (userRepo.count() == 0) {
                User teacher = new User();
                teacher.setName("Иван Иванов");
                teacher.setEmail("teacher@example.com");
                teacher.setRole(Role.TEACHER);
                userRepo.save(teacher);

                User student = new User();
                student.setName("Петр Петров");
                student.setEmail("student@example.com");
                student.setRole(Role.STUDENT);
                userRepo.save(student);
            }

            // 2. Курс, модуль, урок, задание (создаем, если заданий еще нет)
            if (assignmentRepo.count() == 0) {
                User teacher = userRepo.findByEmail("teacher@example.com").orElseThrow();
                Course course = courseRepo.findAll().stream().findFirst().orElseGet(() -> {
                    Category category = categoryRepo.findByName("Программирование").orElseGet(() -> {
                        Category c = new Category();
                        c.setName("Программирование");
                        return categoryRepo.save(c);
                    });
                    Course c = new Course();
                    c.setTitle("Основы Hibernate");
                    c.setDescription("Курс про ORM");
                    c.setCategory(category);
                    c.setTeacher(teacher);
                    c.setStartDate(LocalDate.now());
                    return courseRepo.save(c);
                });

                Module module = new Module();
                module.setTitle("Модуль 1: Введение");
                module.setOrderIndex(1);
                module.setCourse(course);
                moduleRepo.save(module);

                Lesson lesson = new Lesson();
                lesson.setTitle("Урок 1: Что такое ORM?");
                lesson.setContent("ORM - это...");
                lesson.setModule(module);
                lessonRepo.save(lesson);

                Assignment assignment = new Assignment();
                assignment.setTitle("Домашнее задание №1");
                assignment.setDescription("Напишите код для подключения к БД");
                assignment.setMaxScore(100);
                assignment.setDueDate(LocalDateTime.now().plusDays(7));
                assignment.setLesson(lesson);
                assignmentRepo.save(assignment);

                System.out.println("==================================================");
                System.out.println("Тестовое задание создано!");
                System.out.println("ID Задания: " + assignment.getId());
                System.out.println("==================================================");
            }
            if (quizRepo.count() == 0) {
                // Берем первый модуль из базы (он у нас уже создан)
                Module module = moduleRepo.findAll().stream().findFirst().orElseThrow();

                Quiz quiz = new Quiz();
                quiz.setTitle("Тест по основам ORM");
                quiz.setTimeLimitMinutes(15);
                quiz.setModule(module);
                
                Question q1 = new Question();
                q1.setText("Что такое ORM?");
                q1.setType(QuestionType.SINGLE_CHOICE);
                q1.setQuiz(quiz);
                
                AnswerOption opt1 = new AnswerOption();
                opt1.setText("Object-Relational Mapping");
                opt1.setCorrect(true);
                opt1.setQuestion(q1);
                
                AnswerOption opt2 = new AnswerOption();
                opt2.setText("Online Resource Management");
                opt2.setCorrect(false);
                opt2.setQuestion(q1);
                
                q1.getOptions().add(opt1);
                q1.getOptions().add(opt2);
                quiz.getQuestions().add(q1);
                
                quizRepo.save(quiz); // Сохранит тест, вопрос и ответы (благодаря Cascade)
                
                System.out.println("==================================================");
                System.out.println("Тест создан!");
                System.out.println("ID Теста: " + quiz.getId());
                System.out.println("ID Вопроса: " + q1.getId());
                System.out.println("ID Правильного ответа: " + opt1.getId());
                System.out.println("==================================================");
            }
        };
    }
}