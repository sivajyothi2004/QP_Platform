package com.example.pyqp_project_re.service;

import com.example.pyqp_project_re.dto.request.NoteRequest;
import com.example.pyqp_project_re.dto.response.NoteResponse;
import com.example.pyqp_project_re.entity.Note;
import com.example.pyqp_project_re.entity.Subject;
import com.example.pyqp_project_re.entity.User;
import com.example.pyqp_project_re.exception.BadRequestException;
import com.example.pyqp_project_re.exception.ResourceNotFoundException;
import com.example.pyqp_project_re.repository.NoteRepository;
import com.example.pyqp_project_re.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteService {
    
    private final NoteRepository noteRepository;
    private final SubjectRepository subjectRepository;
    private final FileStorageService fileStorageService;
    private final AuthService authService;
    
    /**
     * Upload new note
     */
    @Transactional
    public NoteResponse uploadNote(NoteRequest request, MultipartFile file) {
        // Get current user
        User currentUser = authService.getCurrentUser();
        
        // Get subject
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject", "id", request.getSubjectId()));
        
        // Upload file to Cloudinary
        Map<String, String> uploadResult = fileStorageService.uploadFile(file, "notes");
        
        // Create note
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setDescription(request.getDescription());
        note.setNoteType(request.getNoteType());
        note.setFileUrl(uploadResult.get("url"));
        note.setFilePublicId(uploadResult.get("publicId"));
        note.setFileType(fileStorageService.getFileType(file));
        note.setFileSize(file.getSize());
        note.setDownloadCount(0L);
        note.setViewCount(0L);
        note.setApproved(false); // Requires admin approval
        note.setSubject(subject);
        note.setUploader(currentUser);
        
        note = noteRepository.save(note);
        
        return NoteResponse.fromEntity(note);
    }
    
    /**
     * Get all approved notes
     */
    @Transactional(readOnly = true)
    public List<NoteResponse> getAllApprovedNotes() {
        return noteRepository.findByApproved(true).stream()
                .map(NoteResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get note by ID
     */
    @Transactional
    public NoteResponse getNoteById(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", id));
        
        // Increment view count
        note.setViewCount(note.getViewCount() + 1);
        noteRepository.save(note);
        
        return NoteResponse.fromEntity(note);
    }
    
    /**
     * Get notes by subject
     */
    @Transactional(readOnly = true)
    public List<NoteResponse> getNotesBySubject(Long subjectId) {
        return noteRepository.findBySubjectIdAndApproved(subjectId, true).stream()
                .map(NoteResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get notes by type
     */
    @Transactional(readOnly = true)
    public List<NoteResponse> getNotesByType(Note.NoteType noteType) {
        return noteRepository.findByNoteTypeAndApproved(noteType, true).stream()
                .map(NoteResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get notes by subject and type
     */
    @Transactional(readOnly = true)
    public List<NoteResponse> getNotesBySubjectAndType(Long subjectId, Note.NoteType noteType) {
        return noteRepository.findBySubjectIdAndNoteTypeAndApproved(subjectId, noteType, true).stream()
                .map(NoteResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get my uploaded notes
     */
    @Transactional(readOnly = true)
    public List<NoteResponse> getMyNotes() {
        User currentUser = authService.getCurrentUser();
        return noteRepository.findByUploaderId(currentUser.getId()).stream()
                .map(NoteResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Search notes
     */
    @Transactional(readOnly = true)
    public List<NoteResponse> searchNotes(String keyword) {
        return noteRepository.searchByTitle(keyword).stream()
                .filter(Note::getApproved)
                .map(NoteResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Increment download count
     */
    @Transactional
    public void incrementDownloadCount(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", id));
        
        note.setDownloadCount(note.getDownloadCount() + 1);
        noteRepository.save(note);
    }
    
    /**
     * Update note (owner only)
     */
    @Transactional
    public NoteResponse updateNote(Long id, NoteRequest request) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", id));
        
        // Check ownership
        User currentUser = authService.getCurrentUser();
        if (!note.getUploader().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only update your own notes");
        }
        
        // Update fields
        note.setTitle(request.getTitle());
        note.setDescription(request.getDescription());
        note.setNoteType(request.getNoteType());
        
        // If subject changed
        if (!note.getSubject().getId().equals(request.getSubjectId())) {
            Subject newSubject = subjectRepository.findById(request.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject", "id", request.getSubjectId()));
            note.setSubject(newSubject);
        }
        
        note = noteRepository.save(note);
        return NoteResponse.fromEntity(note);
    }
    
    /**
     * Delete note (owner or admin)
     */
    @Transactional
    public void deleteNote(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", id));
        
        // Check ownership or admin
        User currentUser = authService.getCurrentUser();
        if (!note.getUploader().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.ADMIN) {
            throw new BadRequestException("You can only delete your own notes");
        }
        
        // Delete file from Cloudinary
        if (note.getFilePublicId() != null) {
            fileStorageService.deleteFile(note.getFilePublicId());
        }
        
        noteRepository.delete(note);
    }
    
    /**
     * Get unapproved notes (Admin only)
     */
    @Transactional(readOnly = true)
    public List<NoteResponse> getUnapprovedNotes() {
        return noteRepository.findByApproved(false).stream()
                .map(NoteResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Approve note (Admin only)
     */
    @Transactional
    public NoteResponse approveNote(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", id));
        
        note.setApproved(true);
        note = noteRepository.save(note);
        
        return NoteResponse.fromEntity(note);
    }
}