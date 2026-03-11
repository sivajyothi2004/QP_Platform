package com.example.pyqp_project_re.dto.response;

import com.example.pyqp_project_re.entity.Solution;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolutionResponse {
    
    private Long id;
    private String textContent;
    private String imageUrl;
    private String videoUrl;
    private String solutionType;
    private Integer likeCount;
    private Integer dislikeCount;
    private Integer commentCount;
    private Boolean approved;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Question paper info
    private Long questionPaperId;
    private String questionPaperTitle;
    
    // Author info
    private Long authorId;
    private String authorName;
    private String authorEmail;
    
    // Current user's vote (if authenticated)
    private String userVote; // "LIKE", "DISLIKE", or null
    
    public static SolutionResponse fromEntity(Solution solution) {
        return SolutionResponse.builder()
                .id(solution.getId())
                .textContent(solution.getTextContent())
                .imageUrl(solution.getImageUrl())
                .videoUrl(solution.getVideoUrl())
                .solutionType(solution.getSolutionType().name())
                .likeCount(solution.getLikeCount())
                .dislikeCount(solution.getDislikeCount())
                .commentCount(solution.getComments() != null ? solution.getComments().size() : 0)
                .approved(solution.getApproved())
                .createdAt(solution.getCreatedAt())
                .updatedAt(solution.getUpdatedAt())
                .questionPaperId(solution.getQuestionPaper().getId())
                .questionPaperTitle(solution.getQuestionPaper().getTitle())
                .authorId(solution.getAuthor().getId())
                .authorName(solution.getAuthor().getName())
                .authorEmail(solution.getAuthor().getEmail())
                .build();
    }
    
    public static SolutionResponse fromEntityWithVote(Solution solution, String userVote) {
        SolutionResponse response = fromEntity(solution);
        response.setUserVote(userVote);
        return response;
    }
}