package com.example.pyqp_project_re.controller;

import com.example.pyqp_project_re.dto.request.SolutionRequest;
import com.example.pyqp_project_re.dto.response.ApiResponse;
import com.example.pyqp_project_re.dto.response.SolutionResponse;
import com.example.pyqp_project_re.entity.Solution;
import com.example.pyqp_project_re.service.SolutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/solutions")
@RequiredArgsConstructor
public class SolutionController {
    
    private final SolutionService solutionService;
    
    /**
     * Add solution (Authenticated users)
     * POST /api/solutions
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SolutionResponse>> addSolution(
            @RequestParam("solutionType") Solution.SolutionType solutionType,
            @RequestParam("questionPaperId") Long questionPaperId,
            @RequestParam(value = "textContent", required = false) String textContent,
            @RequestParam(value = "videoUrl", required = false) String videoUrl,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        
        // Create request object
        SolutionRequest request = new SolutionRequest();
        request.setTextContent(textContent);
        request.setVideoUrl(videoUrl);
        request.setSolutionType(solutionType);
        request.setQuestionPaperId(questionPaperId);
        
        SolutionResponse response = solutionService.addSolution(request, image);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Solution added successfully", response));
    }
    
    /**
     * Get solutions by question paper (Public)
     * GET /api/solutions/paper/{paperId}
     */
    @GetMapping("/paper/{paperId}")
    public ResponseEntity<ApiResponse<List<SolutionResponse>>> getSolutionsByPaper(@PathVariable Long paperId) {
        List<SolutionResponse> solutions = solutionService.getSolutionsByPaper(paperId);
        return ResponseEntity.ok(ApiResponse.success("Solutions retrieved successfully", solutions));
    }
    
    /**
     * Get solution by ID (Public)
     * GET /api/solutions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SolutionResponse>> getSolutionById(@PathVariable Long id) {
        SolutionResponse solution = solutionService.getSolutionById(id);
        return ResponseEntity.ok(ApiResponse.success("Solution retrieved successfully", solution));
    }
    
    /**
     * Get top solutions by paper (Public)
     * GET /api/solutions/paper/{paperId}/top
     */
    @GetMapping("/paper/{paperId}/top")
    public ResponseEntity<ApiResponse<List<SolutionResponse>>> getTopSolutions(@PathVariable Long paperId) {
        List<SolutionResponse> solutions = solutionService.getTopSolutionsByPaper(paperId);
        return ResponseEntity.ok(ApiResponse.success("Top solutions retrieved successfully", solutions));
    }
    
    /**
     * Get my solutions (Authenticated)
     * GET /api/solutions/my
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SolutionResponse>>> getMySolutions() {
        List<SolutionResponse> solutions = solutionService.getMySolutions();
        return ResponseEntity.ok(ApiResponse.success("Your solutions retrieved successfully", solutions));
    }
    
    /**
     * Update solution (Owner only)
     * PUT /api/solutions/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SolutionResponse>> updateSolution(
            @PathVariable Long id,
            @Valid @RequestBody SolutionRequest request) {
        SolutionResponse response = solutionService.updateSolution(id, request);
        return ResponseEntity.ok(ApiResponse.success("Solution updated successfully", response));
    }
    
    /**
     * Delete solution (Owner or Admin)
     * DELETE /api/solutions/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteSolution(@PathVariable Long id) {
        solutionService.deleteSolution(id);
        return ResponseEntity.ok(ApiResponse.success("Solution deleted successfully", null));
    }
    
    /**
     * Get unapproved solutions (Admin only)
     * GET /api/admin/solutions/pending
     */
    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<SolutionResponse>>> getUnapprovedSolutions() {
        List<SolutionResponse> solutions = solutionService.getUnapprovedSolutions();
        return ResponseEntity.ok(ApiResponse.success("Pending solutions retrieved successfully", solutions));
    }
    
    /**
     * Approve solution (Admin only)
     * PUT /api/admin/solutions/{id}/approve
     */
    @PutMapping("/admin/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SolutionResponse>> approveSolution(@PathVariable Long id) {
        SolutionResponse response = solutionService.approveSolution(id);
        return ResponseEntity.ok(ApiResponse.success("Solution approved successfully", response));
    }
}