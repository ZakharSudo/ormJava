package com.example.demo.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Assignment;
import com.example.demo.entity.Submission;
import com.example.demo.entity.User;
import com.example.demo.repository.AssignmentRepository;
import com.example.demo.repository.SubmissionRepository;
import com.example.demo.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class SubmissionService {

    private final SubmissionRepository submissionRepo;
    private final AssignmentRepository assignmentRepo;
    private final UserRepository userRepo;

    public SubmissionService(SubmissionRepository submissionRepo, 
                             AssignmentRepository assignmentRepo, 
                             UserRepository userRepo) {
        this.submissionRepo = submissionRepo;
        this.assignmentRepo = assignmentRepo;
        this.userRepo = userRepo;
    }

    // Студент сдает работу
    public Submission submit(Long studentId, Long assignmentId, String content) {
        // Проверяем, не сдавал ли уже
        if (submissionRepo.findByAssignmentIdAndStudentId(assignmentId, studentId).isPresent()) {
            throw new IllegalStateException("Вы уже сдали это задание");
        }

        Assignment assignment = assignmentRepo.findById(assignmentId)
            .orElseThrow(() -> new EntityNotFoundException("Задание не найдено"));
        User student = userRepo.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Студент не найден"));

        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(content);
        submission.setSubmittedAt(LocalDateTime.now());
        
        return submissionRepo.save(submission);
    }

    // Преподаватель ставит оценку
    public Submission grade(Long submissionId, int score, String feedback) {
        Submission submission = submissionRepo.findById(submissionId)
            .orElseThrow(() -> new EntityNotFoundException("Решение не найдено"));

        Integer maxScore = submission.getAssignment().getMaxScore();
        if (maxScore != null && score > maxScore) {
            throw new IllegalArgumentException("Оценка не может быть выше максимального балла");
        }

        submission.setScore(score);
        submission.setFeedback(feedback);

        // ХАК ДЛЯ LAZY LOADING: принудительно инициализируем связи,
        // пока мы находимся внутри транзакции.
        submission.getStudent().getName();         // Загружаем студента
        submission.getAssignment().getTitle();     // Загружаем задание
        
        return submission;
    }
}