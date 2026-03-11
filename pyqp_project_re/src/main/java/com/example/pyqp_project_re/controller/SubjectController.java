package com.example.pyqp_project_re.controller;

import com.example.pyqp_project_re.dto.request.SubjectRequest;
import com.example.pyqp_project_re.dto.response.ApiResponse;
import com.example.pyqp_project_re.dto.response.SubjectResponse;
import com.example.pyqp_project_re.service.SubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {
    
    private final SubjectService subjectService;
    
    /**
     * Create new subject (Admin only)
     * POST /api/subjects
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SubjectResponse>> createSubject(
            @Valid @RequestBody SubjectRequest request) {
        SubjectResponse response = subjectService.createSubject(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Subject created successfully", response));
    }
    
    /**
     * Get all subjects (Public)
     * GET /api/subjects
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getAllSubjects() {
        List<SubjectResponse> subjects = subjectService.getAllSubjects();
        return ResponseEntity.ok(ApiResponse.success("Subjects retrieved successfully", subjects));
    }
    
    /**
     * Get subject by ID (Public)
     * GET /api/subjects/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SubjectResponse>> getSubjectById(@PathVariable Long id) {
        SubjectResponse subject = subjectService.getSubjectById(id);
        return ResponseEntity.ok(ApiResponse.success("Subject retrieved successfully", subject));
    }
    
    /**
     * Get subject by course code (Public)
     * GET /api/subjects/code/{courseCode}
     */
    @GetMapping("/code/{courseCode}")
    public ResponseEntity<ApiResponse<SubjectResponse>> getSubjectByCourseCode(
            @PathVariable String courseCode) {
        SubjectResponse subject = subjectService.getSubjectByCourseCode(courseCode);
        return ResponseEntity.ok(ApiResponse.success("Subject retrieved successfully", subject));
    }
    
    /**
     * Get subjects by semester (Public)
     * GET /api/subjects/semester/{semester}
     */
    @GetMapping("/semester/{semester}")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getSubjectsBySemester(
            @PathVariable Integer semester) {
        List<SubjectResponse> subjects = subjectService.getSubjectsBySemester(semester);
        return ResponseEntity.ok(ApiResponse.success("Subjects retrieved successfully", subjects));
    }
    
    /**
     * Get subjects by department (Public)
     * GET /api/subjects/department/{department}
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getSubjectsByDepartment(
            @PathVariable String department) {
        List<SubjectResponse> subjects = subjectService.getSubjectsByDepartment(department);
        return ResponseEntity.ok(ApiResponse.success("Subjects retrieved successfully", subjects));
    }
    
    /**
     * Search subjects (Public)
     * GET /api/subjects/search?keyword=math
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> searchSubjects(
            @RequestParam String keyword) {
        List<SubjectResponse> subjects = subjectService.searchSubjects(keyword);
        return ResponseEntity.ok(ApiResponse.success("Search completed successfully", subjects));
    }
    
    /**
     * Get subjects by semester and department (Public)
     * GET /api/subjects/filter?semester=3&department=CSE
     */
    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> filterSubjects(
            @RequestParam Integer semester,
            @RequestParam String department) {
        List<SubjectResponse> subjects = subjectService.getSubjectsBySemesterAndDepartment(semester, department);
        return ResponseEntity.ok(ApiResponse.success("Subjects filtered successfully", subjects));
    }
    
    /**
     * Get all semesters (Public)
     * GET /api/subjects/meta/semesters
     */
    @GetMapping("/meta/semesters")
    public ResponseEntity<ApiResponse<List<Integer>>> getAllSemesters() {
        List<Integer> semesters = subjectService.getAllSemesters();
        return ResponseEntity.ok(ApiResponse.success("Semesters retrieved successfully", semesters));
    }
    
    /**
     * Get all departments (Public)
     * GET /api/subjects/meta/departments
     */
    @GetMapping("/meta/departments")
    public ResponseEntity<ApiResponse<List<String>>> getAllDepartments() {
        List<String> departments = subjectService.getAllDepartments();
        return ResponseEntity.ok(ApiResponse.success("Departments retrieved successfully", departments));
    }
    
    /**
     * Update subject (Admin only)
     * PUT /api/subjects/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SubjectResponse>> updateSubject(
            @PathVariable Long id,
            @Valid @RequestBody SubjectRequest request) {
        SubjectResponse response = subjectService.updateSubject(id, request);
        return ResponseEntity.ok(ApiResponse.success("Subject updated successfully", response));
    }
    
    /**
     * Delete subject (Admin only)
     * DELETE /api/subjects/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSubject(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.ok(ApiResponse.success("Subject deleted successfully", null));
    }
}