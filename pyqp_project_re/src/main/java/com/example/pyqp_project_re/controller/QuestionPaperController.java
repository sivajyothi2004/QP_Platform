package com.example.pyqp_project_re.controller;

import com.example.pyqp_project_re.dto.request.QuestionPaperRequest;
import com.example.pyqp_project_re.dto.response.ApiResponse;
import com.example.pyqp_project_re.dto.response.QuestionPaperResponse;
import com.example.pyqp_project_re.entity.QuestionPaper;
import com.example.pyqp_project_re.service.QuestionPaperService;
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
@RequestMapping("/api/papers")
@RequiredArgsConstructor
public class QuestionPaperController {
    
    private final QuestionPaperService questionPaperService;
    
    /**
     * Upload question paper (Authenticated users)
     * POST /api/papers
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<QuestionPaperResponse>> uploadPaper(
            @RequestParam("title") String title,
            @RequestParam("academicYear") String academicYear,
            @RequestParam("examType") QuestionPaper.ExamType examType,
            @RequestParam("subjectId") Long subjectId,
            @RequestParam("file") MultipartFile file) {
        
        // Create request object
        QuestionPaperRequest request = new QuestionPaperRequest();
        request.setTitle(title);
        request.setAcademicYear(academicYear);
        request.setExamType(examType);
        request.setSubjectId(subjectId);
        
        QuestionPaperResponse response = questionPaperService.uploadQuestionPaper(request, file);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Question paper uploaded successfully. Pending admin approval.", response));
    }
    
    /**
     * Get all approved papers (Public)
     * GET /api/papers
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> getAllPapers() {
        List<QuestionPaperResponse> papers = questionPaperService.getAllApprovedPapers();
        return ResponseEntity.ok(ApiResponse.success("Papers retrieved successfully", papers));
    }
    
    /**
     * Get paper by ID (Public)
     * GET /api/papers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionPaperResponse>> getPaperById(@PathVariable Long id) {
        QuestionPaperResponse paper = questionPaperService.getPaperById(id);
        return ResponseEntity.ok(ApiResponse.success("Paper retrieved successfully", paper));
    }
    
    /**
     * Get papers by subject (Public)
     * GET /api/papers/subject/{subjectId}
     */
    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> getPapersBySubject(@PathVariable Long subjectId) {
        List<QuestionPaperResponse> papers = questionPaperService.getPapersBySubject(subjectId);
        return ResponseEntity.ok(ApiResponse.success("Papers retrieved successfully", papers));
    }
    
    /**
     * Get papers by exam type (Public)
     * GET /api/papers/type/{examType}
     */
    @GetMapping("/type/{examType}")
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> getPapersByExamType(
            @PathVariable QuestionPaper.ExamType examType) {
        List<QuestionPaperResponse> papers = questionPaperService.getPapersByExamType(examType);
        return ResponseEntity.ok(ApiResponse.success("Papers retrieved successfully", papers));
    }
    
    /**
     * Get papers by subject and exam type (Public)
     * GET /api/papers/subject/{subjectId}/type/{examType}
     */
    @GetMapping("/subject/{subjectId}/type/{examType}")
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> getPapersBySubjectAndType(
            @PathVariable Long subjectId,
            @PathVariable QuestionPaper.ExamType examType) {
        List<QuestionPaperResponse> papers = questionPaperService.getPapersBySubjectAndExamType(subjectId, examType);
        return ResponseEntity.ok(ApiResponse.success("Papers retrieved successfully", papers));
    }
    
    /**
     * Get papers by academic year (Public)
     * GET /api/papers/year/{year}
     */
    @GetMapping("/year/{year}")
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> getPapersByYear(@PathVariable String year) {
        List<QuestionPaperResponse> papers = questionPaperService.getPapersByAcademicYear(year);
        return ResponseEntity.ok(ApiResponse.success("Papers retrieved successfully", papers));
    }
    
    /**
     * Get papers by subject and year (Public)
     * GET /api/papers/subject/{subjectId}/year/{year}
     */
    @GetMapping("/subject/{subjectId}/year/{year}")
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> getPapersBySubjectAndYear(
            @PathVariable Long subjectId,
            @PathVariable String year) {
        List<QuestionPaperResponse> papers = questionPaperService.getPapersBySubjectAndYear(subjectId, year);
        return ResponseEntity.ok(ApiResponse.success("Papers retrieved successfully", papers));
    }
    
    /**
     * Get my uploaded papers (Authenticated)
     * GET /api/papers/my
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> getMyPapers() {
        List<QuestionPaperResponse> papers = questionPaperService.getMyPapers();
        return ResponseEntity.ok(ApiResponse.success("Your papers retrieved successfully", papers));
    }
    
    /**
     * Search papers (Public)
     * GET /api/papers/search?keyword=data
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> searchPapers(@RequestParam String keyword) {
        List<QuestionPaperResponse> papers = questionPaperService.searchPapers(keyword);
        return ResponseEntity.ok(ApiResponse.success("Search completed successfully", papers));
    }
    
    /**
     * Get all academic years (Public)
     * GET /api/papers/meta/years
     */
    @GetMapping("/meta/years")
    public ResponseEntity<ApiResponse<List<String>>> getAllAcademicYears() {
        List<String> years = questionPaperService.getAllAcademicYears();
        return ResponseEntity.ok(ApiResponse.success("Academic years retrieved successfully", years));
    }
    
    /**
     * Update paper (Owner only)
     * PUT /api/papers/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<QuestionPaperResponse>> updatePaper(
            @PathVariable Long id,
            @Valid @RequestBody QuestionPaperRequest request) {
        QuestionPaperResponse response = questionPaperService.updatePaper(id, request);
        return ResponseEntity.ok(ApiResponse.success("Paper updated successfully", response));
    }
    
    /**
     * Delete paper (Owner or Admin)
     * DELETE /api/papers/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deletePaper(@PathVariable Long id) {
        questionPaperService.deletePaper(id);
        return ResponseEntity.ok(ApiResponse.success("Paper deleted successfully", null));
    }
    
    /**
     * Get unapproved papers (Admin only)
     * GET /api/admin/papers/pending
     */
    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<QuestionPaperResponse>>> getUnapprovedPapers() {
        List<QuestionPaperResponse> papers = questionPaperService.getUnapprovedPapers();
        return ResponseEntity.ok(ApiResponse.success("Pending papers retrieved successfully", papers));
    }
    
    /**
     * Approve paper (Admin only)
     * PUT /api/admin/papers/{id}/approve
     */
    @PutMapping("/admin/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<QuestionPaperResponse>> approvePaper(@PathVariable Long id) {
        QuestionPaperResponse response = questionPaperService.approvePaper(id);
        return ResponseEntity.ok(ApiResponse.success("Paper approved successfully", response));
    }
}