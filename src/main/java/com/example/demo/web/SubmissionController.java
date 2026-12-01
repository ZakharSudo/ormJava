package com.example.demo.web;

import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Submission;
import com.example.demo.service.SubmissionService;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    public record SubmitRequest(Long studentId, Long assignmentId, String content) {}
    public record GradeRequest(int score, String feedback) {}
    
    public record SubmissionResponse(Long id, Long studentId, String studentName, 
                                     Long assignmentId, String assignmentTitle, 
                                     String content, Integer score, String feedback, LocalDateTime submittedAt) {}

    // Сдать задание (POST)
    @PostMapping
    public SubmissionResponse submit(@RequestBody SubmitRequest req) {
        Submission sub = submissionService.submit(req.studentId(), req.assignmentId(), req.content());
        return mapToResponse(sub);
    }

    // Оценить задание (PUT)
    @PutMapping("/{submissionId}/grade")
    public SubmissionResponse grade(@PathVariable Long submissionId, @RequestBody GradeRequest req) {
        Submission sub = submissionService.grade(submissionId, req.score(), req.feedback());
        return mapToResponse(sub);
    }

    // Вспомогательный метод для преобразования в DTO
    private SubmissionResponse mapToResponse(Submission sub) {
        return new SubmissionResponse(
            sub.getId(),
            sub.getStudent().getId(),
            sub.getStudent().getName(),
            sub.getAssignment().getId(),
            sub.getAssignment().getTitle(),
            sub.getContent(),
            sub.getScore(),
            sub.getFeedback(),
            sub.getSubmittedAt()
        );
    }
}