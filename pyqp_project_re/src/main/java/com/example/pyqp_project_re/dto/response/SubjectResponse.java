package com.example.pyqp_project_re.dto.response;

import com.example.pyqp_project_re.entity.Subject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectResponse {
    
    private Long id;
    private String name;
    private String courseCode;
    private Integer semester;
    private String department;
    private String description;
    private Long questionPaperCount;
    private Long noteCount;
    private LocalDateTime createdAt;
    
    // Convert Entity to Response DTO
    public static SubjectResponse fromEntity(Subject subject) {
        return SubjectResponse.builder()
                .id(subject.getId())
                .name(subject.getName())
                .courseCode(subject.getCourseCode())
                .semester(subject.getSemester())
                .department(subject.getDepartment())
                .description(subject.getDescription())
                .questionPaperCount((long) subject.getQuestionPapers().size())
                .noteCount((long) subject.getNotes().size())
                .createdAt(subject.getCreatedAt())
                .build();
    }
    
    // Convert Entity to Response DTO (without counting - for performance)
    public static SubjectResponse fromEntityWithoutCounts(Subject subject) {
        return SubjectResponse.builder()
                .id(subject.getId())
                .name(subject.getName())
                .courseCode(subject.getCourseCode())
                .semester(subject.getSemester())
                .department(subject.getDepartment())
                .description(subject.getDescription())
                .createdAt(subject.getCreatedAt())
                .build();
    }
}