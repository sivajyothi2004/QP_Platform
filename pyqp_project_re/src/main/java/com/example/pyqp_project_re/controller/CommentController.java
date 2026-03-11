package com.example.pyqp_project_re.controller;

import com.example.pyqp_project_re.dto.request.CommentRequest;
import com.example.pyqp_project_re.dto.response.ApiResponse;
import com.example.pyqp_project_re.dto.response.CommentResponse;
import com.example.pyqp_project_re.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    
    private final CommentService commentService;
    
    /**
     * Add comment (Authenticated users)
     * POST /api/comments
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(@Valid @RequestBody CommentRequest request) {
        CommentResponse response = commentService.addComment(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment added successfully", response));
    }
    
    /**
     * Get comments by solution (Public)
     * GET /api/comments/solution/{solutionId}
     */
    @GetMapping("/solution/{solutionId}")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getCommentsBySolution(@PathVariable Long solutionId) {
        List<CommentResponse> comments = commentService.getCommentsBySolution(solutionId);
        return ResponseEntity.ok(ApiResponse.success("Comments retrieved successfully", comments));
    }
    
    /**
     * Get comment by ID (Public)
     * GET /api/comments/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CommentResponse>> getCommentById(@PathVariable Long id) {
        CommentResponse comment = commentService.getCommentById(id);
        return ResponseEntity.ok(ApiResponse.success("Comment retrieved successfully", comment));
    }
    
    /**
     * Get my comments (Authenticated)
     * GET /api/comments/my
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getMyComments() {
        List<CommentResponse> comments = commentService.getMyComments();
        return ResponseEntity.ok(ApiResponse.success("Your comments retrieved successfully", comments));
    }
    
    /**
     * Update comment (Owner only)
     * PUT /api/comments/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable Long id,
            @RequestParam String content) {
        CommentResponse response = commentService.updateComment(id, content);
        return ResponseEntity.ok(ApiResponse.success("Comment updated successfully", response));
    }
    
    /**
     * Delete comment (Owner or Admin)
     * DELETE /api/comments/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully", null));
    }
}