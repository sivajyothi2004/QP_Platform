package com.example.pyqp_project_re.dto.response;

import com.example.pyqp_project_re.entity.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {
    
    private Long id;
    private String content;
    private Boolean edited;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Solution info
    private Long solutionId;
    
    // User info
    private Long userId;
    private String userName;
    private String userEmail;
    
    // Parent comment (for replies)
    private Long parentCommentId;
    
    // Replies to this comment
    private List<CommentResponse> replies;
    
    // Is current user the owner
    private Boolean isOwner;
    
    public static CommentResponse fromEntity(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .edited(comment.getEdited())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .solutionId(comment.getSolution().getId())
                .userId(comment.getUser().getId())
                .userName(comment.getUser().getName())
                .userEmail(comment.getUser().getEmail())
                .parentCommentId(comment.getParentComment() != null ? comment.getParentComment().getId() : null)
                .replies(new ArrayList<>())
                .isOwner(false)
                .build();
    }
    
    public static CommentResponse fromEntityWithOwnership(Comment comment, Long currentUserId) {
        CommentResponse response = fromEntity(comment);
        response.setIsOwner(comment.getUser().getId().equals(currentUserId));
        return response;
    }
}