package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.AnswerOption;
import com.example.demo.entity.Question;
import com.example.demo.entity.Quiz;
import com.example.demo.entity.QuizSubmission;
import com.example.demo.entity.User;
import com.example.demo.repository.QuizRepository;
import com.example.demo.repository.QuizSubmissionRepository;
import com.example.demo.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class QuizService {

    private final QuizRepository quizRepo;
    private final QuizSubmissionRepository quizSubmissionRepo;
    private final UserRepository userRepo;

    public QuizService(QuizRepository quizRepo, QuizSubmissionRepository quizSubmissionRepo, UserRepository userRepo) {
        this.quizRepo = quizRepo;
        this.quizSubmissionRepo = quizSubmissionRepo;
        this.userRepo = userRepo;
    }

    public QuizSubmission takeQuiz(Long studentId, Long quizId, Map<Long, List<Long>> answers) {
        Quiz quiz = quizRepo.findById(quizId)
            .orElseThrow(() -> new EntityNotFoundException("Тест не найден"));
        User student = userRepo.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Студент не найден"));

        int correctCount = 0;
        int maxScore = 0;

        for (Question question : quiz.getQuestions()) {
            maxScore++;
            // Получаем ID всех правильных вариантов для этого вопроса
            Set<Long> correctOptionIds = question.getOptions().stream()
                .filter(AnswerOption::isCorrect)
                .map(AnswerOption::getId)
                .collect(Collectors.toSet());

            // Получаем то, что выбрал студент (из переданного JSON)
            List<Long> selectedList = answers.get(question.getId());
            Set<Long> selectedOptionIds = selectedList != null ? new HashSet<>(selectedList) : new HashSet<>();

            // Сравниваем
            if (selectedOptionIds.equals(correctOptionIds)) {
                correctCount++;
            }
        }

        QuizSubmission submission = new QuizSubmission();
        submission.setQuiz(quiz);
        submission.setStudent(student);
        submission.setScore(correctCount);
        submission.setMaxScore(maxScore);
        submission.setTakenAt(LocalDateTime.now());

        // Хак от Lazy Loading для контроллера (как в SubmissionService)
        submission.getQuiz().getTitle();
        submission.getStudent().getName();

        return quizSubmissionRepo.save(submission);
    }
}