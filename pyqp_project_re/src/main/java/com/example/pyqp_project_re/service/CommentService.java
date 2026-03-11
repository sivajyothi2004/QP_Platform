package com.example.pyqp_project_re.service;

import com.example.pyqp_project_re.dto.request.CommentRequest;
import com.example.pyqp_project_re.dto.response.CommentResponse;
import com.example.pyqp_project_re.entity.Comment;
import com.example.pyqp_project_re.entity.Solution;
import com.example.pyqp_project_re.entity.User;
import com.example.pyqp_project_re.exception.BadRequestException;
import com.example.pyqp_project_re.exception.ResourceNotFoundException;
import com.example.pyqp_project_re.repository.CommentRepository;
import com.example.pyqp_project_re.repository.SolutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final SolutionRepository solutionRepository;
    private final AuthService authService;
    
    /**
     * Add comment to solution
     */
    @Transactional
    public CommentResponse addComment(CommentRequest request) {
        // Get current user
        User currentUser = authService.getCurrentUser();
        
        // Get solution
        Solution solution = solutionRepository.findById(request.getSolutionId())
                .orElseThrow(() -> new ResourceNotFoundException("Solution", "id", request.getSolutionId()));
        
        // Create comment
        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setSolution(solution);
        comment.setUser(currentUser);
        comment.setEdited(false);
        
        // Handle parent comment (for replies)
        if (request.getParentCommentId() != null) {
            Comment parentComment = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", request.getParentCommentId()));
            comment.setParentComment(parentComment);
        }
        
        comment = commentRepository.save(comment);
        
        return CommentResponse.fromEntityWithOwnership(comment, currentUser.getId());
    }
    
    /**
     * Get comments by solution (with threaded structure)
     */
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsBySolution(Long solutionId) {
        List<Comment> allComments = commentRepository.findBySolutionIdOrderByCreatedAt(solutionId);
        
        // Get current user ID if authenticated
        Long currentUserId = null;
        try {
            currentUserId = authService.getCurrentUser().getId();
        } catch (Exception e) {
            // User not authenticated
        }
        
        // Separate top-level comments and replies
        List<Comment> topLevelComments = new ArrayList<>();
        Map<Long, List<Comment>> repliesByParentId = allComments.stream()
                .filter(c -> c.getParentComment() != null)
                .collect(Collectors.groupingBy(c -> c.getParentComment().getId()));
        
        for (Comment comment : allComments) {
            if (comment.getParentComment() == null) {
                topLevelComments.add(comment);
            }
        }
        
        // Build response with replies
        Long finalCurrentUserId = currentUserId;
        return topLevelComments.stream()
                .map(comment -> buildCommentWithReplies(comment, repliesByParentId, finalCurrentUserId))
                .collect(Collectors.toList());
    }
    
    /**
     * Build comment response with nested replies
     */
    private CommentResponse buildCommentWithReplies(Comment comment, 
                                                     Map<Long, List<Comment>> repliesByParentId,
                                                     Long currentUserId) {
        CommentResponse response = currentUserId != null 
            ? CommentResponse.fromEntityWithOwnership(comment, currentUserId)
            : CommentResponse.fromEntity(comment);
        
        // Add replies
        List<Comment> replies = repliesByParentId.getOrDefault(comment.getId(), new ArrayList<>());
        response.setReplies(replies.stream()
                .map(reply -> currentUserId != null 
                    ? CommentResponse.fromEntityWithOwnership(reply, currentUserId)
                    : CommentResponse.fromEntity(reply))
                .collect(Collectors.toList()));
        
        return response;
    }
    
    /**
     * Get comment by ID
     */
    @Transactional(readOnly = true)
    public CommentResponse getCommentById(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        
        try {
            Long currentUserId = authService.getCurrentUser().getId();
            return CommentResponse.fromEntityWithOwnership(comment, currentUserId);
        } catch (Exception e) {
            return CommentResponse.fromEntity(comment);
        }
    }
    
    /**
     * Update comment (owner only)
     */
    @Transactional
    public CommentResponse updateComment(Long id, String newContent) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        
        // Check ownership
        User currentUser = authService.getCurrentUser();
        if (!comment.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only update your own comments");
        }
        
        // Update content
        comment.setContent(newContent);
        comment.setEdited(true);
        comment = commentRepository.save(comment);
        
        return CommentResponse.fromEntityWithOwnership(comment, currentUser.getId());
    }
    
    /**
     * Delete comment (owner or admin)
     */
    @Transactional
    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        
        // Check ownership or admin
        User currentUser = authService.getCurrentUser();
        if (!comment.getUser().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.ADMIN) {
            throw new BadRequestException("You can only delete your own comments");
        }
        
        commentRepository.delete(comment);
    }
    
    /**
     * Get my comments
     */
    @Transactional(readOnly = true)
    public List<CommentResponse> getMyComments() {
        User currentUser = authService.getCurrentUser();
        return commentRepository.findByUserId(currentUser.getId()).stream()
                .map(comment -> CommentResponse.fromEntityWithOwnership(comment, currentUser.getId()))
                .collect(Collectors.toList());
    }
}