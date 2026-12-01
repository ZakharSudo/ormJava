package com.example.demo.web;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.QuizSubmission;
import com.example.demo.service.QuizService;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    public record TakeQuizRequest(Long studentId, Map<Long, List<Long>> answers) {}
    
    public record QuizResultResponse(Long id, Long quizId, String quizTitle, Long studentId, 
                                     String studentName, Integer score, Integer maxScore, LocalDateTime takenAt) {}

    @PostMapping("/{quizId}/take")
    public QuizResultResponse takeQuiz(@PathVariable Long quizId, @RequestBody TakeQuizRequest req) {
        QuizSubmission sub = quizService.takeQuiz(req.studentId(), quizId, req.answers());
        return new QuizResultResponse(
            sub.getId(),
            sub.getQuiz().getId(),
            sub.getQuiz().getTitle(),
            sub.getStudent().getId(),
            sub.getStudent().getName(),
            sub.getScore(),
            sub.getMaxScore(),
            sub.getTakenAt()
        );
    }
}