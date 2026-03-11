package com.example.pyqp_project_re.controller;

import com.example.pyqp_project_re.dto.response.ApiResponse;
import com.example.pyqp_project_re.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/solutions/{solutionId}")
@RequiredArgsConstructor
public class LikeController {
    
    private final LikeService likeService;
    
    /**
     * Like a solution
     * POST /api/solutions/{solutionId}/like
     */
    @PostMapping("/like")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> likeSolution(@PathVariable Long solutionId) {
        String message = likeService.toggleLike(solutionId);
        return ResponseEntity.ok(ApiResponse.success(message, null));
    }
    
    /**
     * Dislike a solution
     * POST /api/solutions/{solutionId}/dislike
     */
    @PostMapping("/dislike")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> dislikeSolution(@PathVariable Long solutionId) {
        String message = likeService.toggleDislike(solutionId);
        return ResponseEntity.ok(ApiResponse.success(message, null));
    }
    
    /**
     * Remove vote (like or dislike)
     * DELETE /api/solutions/{solutionId}/vote
     */
    @DeleteMapping("/vote")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> removeVote(@PathVariable Long solutionId) {
        likeService.removeVote(solutionId);
        return ResponseEntity.ok(ApiResponse.success("Vote removed", null));
    }
    
    /**
     * Get user's vote on a solution
     * GET /api/solutions/{solutionId}/vote
     */
    @GetMapping("/vote")
    public ResponseEntity<ApiResponse<String>> getUserVote(@PathVariable Long solutionId) {
        String vote = likeService.getUserVote(solutionId);
        return ResponseEntity.ok(ApiResponse.success("Vote retrieved", vote));
    }
}