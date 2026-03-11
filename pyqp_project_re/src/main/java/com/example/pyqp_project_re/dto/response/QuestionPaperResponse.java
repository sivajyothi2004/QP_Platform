package com.example.pyqp_project_re.dto.response;

import com.example.pyqp_project_re.entity.QuestionPaper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionPaperResponse {
    
    private Long id;
    private String title;
    private String academicYear;
    private String examType;
    private String fileUrl;
    private String fileType;
    private Long viewCount;
    private Integer solutionCount;
    private Boolean approved;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Subject info
    private Long subjectId;
    private String subjectName;
    private String courseCode;
    private Integer semester;
    
    // Uploader info
    private Long uploaderId;
    private String uploaderName;
    private String uploaderEmail;
    
    public static QuestionPaperResponse fromEntity(QuestionPaper paper) {
        return QuestionPaperResponse.builder()
                .id(paper.getId())
                .title(paper.getTitle())
                .academicYear(paper.getAcademicYear())
                .examType(paper.getExamType().name())
                .fileUrl(paper.getFileUrl())
                .fileType(paper.getFileType())
                .viewCount(paper.getViewCount())
                .solutionCount(paper.getSolutions() != null ? paper.getSolutions().size() : 0)
                .approved(paper.getApproved())
                .createdAt(paper.getCreatedAt())
                .updatedAt(paper.getUpdatedAt())
                .subjectId(paper.getSubject().getId())
                .subjectName(paper.getSubject().getName())
                .courseCode(paper.getSubject().getCourseCode())
                .semester(paper.getSubject().getSemester())
                .uploaderId(paper.getUploader().getId())
                .uploaderName(paper.getUploader().getName())
                .uploaderEmail(paper.getUploader().getEmail())
                .build();
    }
}