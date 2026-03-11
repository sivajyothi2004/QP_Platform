package com.example.pyqp_project_re.dto.request;

import com.example.pyqp_project_re.entity.QuestionPaper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionPaperRequest {
    
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters")
    private String title;
    
    @NotBlank(message = "Academic year is required")
    @Size(min = 7, max = 20, message = "Academic year format: 2023-2024")
    private String academicYear;
    
    @NotNull(message = "Exam type is required")
    private QuestionPaper.ExamType examType;
    
    @NotNull(message = "Subject ID is required")
    private Long subjectId;
    
    // File will be sent as multipart/form-data
}