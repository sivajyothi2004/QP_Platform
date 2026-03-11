package com.example.pyqp_project_re.dto.request;

import com.example.pyqp_project_re.entity.Solution;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolutionRequest {
    
    @Size(max = 10000, message = "Text content cannot exceed 10000 characters")
    private String textContent;
    
    @Size(max = 500, message = "Video URL cannot exceed 500 characters")
    private String videoUrl;
    
    @NotNull(message = "Solution type is required")
    private Solution.SolutionType solutionType;
    
    @NotNull(message = "Question paper ID is required")
    private Long questionPaperId;
    
    // Image file will be sent as multipart/form-data (optional)
}