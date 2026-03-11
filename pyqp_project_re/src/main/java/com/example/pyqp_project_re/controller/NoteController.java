package com.example.pyqp_project_re.controller;

import com.example.pyqp_project_re.dto.request.NoteRequest;
import com.example.pyqp_project_re.dto.response.ApiResponse;
import com.example.pyqp_project_re.dto.response.NoteResponse;
import com.example.pyqp_project_re.entity.Note;
import com.example.pyqp_project_re.service.NoteService;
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
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {
    
    private final NoteService noteService;
    
    /**
     * Upload note (Authenticated users)
     * POST /api/notes
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NoteResponse>> uploadNote(
            @RequestParam("title") String title,
            @RequestParam("noteType") Note.NoteType noteType,
            @RequestParam("subjectId") Long subjectId,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("file") MultipartFile file) {
        
        // Create request object
        NoteRequest request = new NoteRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setNoteType(noteType);
        request.setSubjectId(subjectId);
        
        NoteResponse response = noteService.uploadNote(request, file);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Note uploaded successfully. Pending admin approval.", response));
    }
    
    /**
     * Get all approved notes (Public)
     * GET /api/notes
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getAllNotes() {
        List<NoteResponse> notes = noteService.getAllApprovedNotes();
        return ResponseEntity.ok(ApiResponse.success("Notes retrieved successfully", notes));
    }
    
    /**
     * Get note by ID (Public)
     * GET /api/notes/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NoteResponse>> getNoteById(@PathVariable Long id) {
        NoteResponse note = noteService.getNoteById(id);
        return ResponseEntity.ok(ApiResponse.success("Note retrieved successfully", note));
    }
    
    /**
     * Get notes by subject (Public)
     * GET /api/notes/subject/{subjectId}
     */
    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getNotesBySubject(@PathVariable Long subjectId) {
        List<NoteResponse> notes = noteService.getNotesBySubject(subjectId);
        return ResponseEntity.ok(ApiResponse.success("Notes retrieved successfully", notes));
    }
    
    /**
     * Get notes by type (Public)
     * GET /api/notes/type/{noteType}
     */
    @GetMapping("/type/{noteType}")
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getNotesByType(@PathVariable Note.NoteType noteType) {
        List<NoteResponse> notes = noteService.getNotesByType(noteType);
        return ResponseEntity.ok(ApiResponse.success("Notes retrieved successfully", notes));
    }
    
    /**
     * Get notes by subject and type (Public)
     * GET /api/notes/subject/{subjectId}/type/{noteType}
     */
    @GetMapping("/subject/{subjectId}/type/{noteType}")
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getNotesBySubjectAndType(
            @PathVariable Long subjectId,
            @PathVariable Note.NoteType noteType) {
        List<NoteResponse> notes = noteService.getNotesBySubjectAndType(subjectId, noteType);
        return ResponseEntity.ok(ApiResponse.success("Notes retrieved successfully", notes));
    }
    
    /**
     * Get my uploaded notes (Authenticated)
     * GET /api/notes/my
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getMyNotes() {
        List<NoteResponse> notes = noteService.getMyNotes();
        return ResponseEntity.ok(ApiResponse.success("Your notes retrieved successfully", notes));
    }
    
    /**
     * Search notes (Public)
     * GET /api/notes/search?keyword=data
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<NoteResponse>>> searchNotes(@RequestParam String keyword) {
        List<NoteResponse> notes = noteService.searchNotes(keyword);
        return ResponseEntity.ok(ApiResponse.success("Search completed successfully", notes));
    }
    
    /**
     * Track download (Public)
     * POST /api/notes/{id}/download
     */
    @PostMapping("/{id}/download")
    public ResponseEntity<ApiResponse<Void>> trackDownload(@PathVariable Long id) {
        noteService.incrementDownloadCount(id);
        return ResponseEntity.ok(ApiResponse.success("Download tracked", null));
    }
    
    /**
     * Update note (Owner only)
     * PUT /api/notes/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NoteResponse>> updateNote(
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request) {
        NoteResponse response = noteService.updateNote(id, request);
        return ResponseEntity.ok(ApiResponse.success("Note updated successfully", response));
    }
    
    /**
     * Delete note (Owner or Admin)
     * DELETE /api/notes/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
        return ResponseEntity.ok(ApiResponse.success("Note deleted successfully", null));
    }
    
    /**
     * Get unapproved notes (Admin only)
     * GET /api/admin/notes/pending
     */
    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getUnapprovedNotes() {
        List<NoteResponse> notes = noteService.getUnapprovedNotes();
        return ResponseEntity.ok(ApiResponse.success("Pending notes retrieved successfully", notes));
    }
    
    /**
     * Approve note (Admin only)
     * PUT /api/admin/notes/{id}/approve
     */
    @PutMapping("/admin/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<NoteResponse>> approveNote(@PathVariable Long id) {
        NoteResponse response = noteService.approveNote(id);
        return ResponseEntity.ok(ApiResponse.success("Note approved successfully", response));
    }
}