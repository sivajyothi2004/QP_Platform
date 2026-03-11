package com.example.pyqp_project_re.repository;

import com.example.pyqp_project_re.entity.Note;
import com.example.pyqp_project_re.entity.Note.NoteType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    
    // Find all notes for a subject
    List<Note> findBySubjectId(Long subjectId);
    
    // Find approved notes for a subject
    List<Note> findBySubjectIdAndApproved(Long subjectId, Boolean approved);
    
    // Find notes by type
    List<Note> findByNoteType(NoteType noteType);
    
    // Find approved notes by type
    List<Note> findByNoteTypeAndApproved(NoteType noteType, Boolean approved);
    
    // Find notes by subject and type
    List<Note> findBySubjectIdAndNoteType(Long subjectId, NoteType noteType);
    
    // Find approved notes by subject and type
    List<Note> findBySubjectIdAndNoteTypeAndApproved(Long subjectId, NoteType noteType, Boolean approved);
    
    // Find notes by uploader
    List<Note> findByUploaderId(Long uploaderId);
    
    // Find unapproved notes (for admin)
    List<Note> findByApproved(Boolean approved);
    
    // Search notes by title
    @Query("SELECT n FROM Note n WHERE LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Note> searchByTitle(@Param("keyword") String keyword);
    
    // Get most downloaded notes
    @Query("SELECT n FROM Note n WHERE n.approved = true ORDER BY n.downloadCount DESC")
    List<Note> findTopDownloadedNotes();
    
    // Count notes by subject
    long countBySubjectId(Long subjectId);
    
    // Count approved notes by subject
    long countBySubjectIdAndApproved(Long subjectId, Boolean approved);
}