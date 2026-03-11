package com.example.pyqp_project_re.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Note {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(length = 2000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "note_type", nullable = false)
    private NoteType noteType;
    
    @Column(name = "file_url", nullable = false)
    private String fileUrl; // Cloudinary URL
    
    @Column(name = "file_public_id")
    private String filePublicId; // For Cloudinary deletion
    
    @Column(name = "file_type")
    private String fileType; // PDF, IMAGE, ZIP
    
    @Column(name = "file_size")
    private Long fileSize; // in bytes
    
    @Column(name = "download_count")
    private Long downloadCount = 0L;
    
    @Column(name = "view_count")
    private Long viewCount = 0L;
    
    @Column(nullable = false)
    private Boolean approved = false; // Admin approval
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploader_id", nullable = false)
    private User uploader;
    
    // Enums
    public enum NoteType {
        HANDWRITTEN,           // Handwritten notes (scanned/photos)
        TYPED,                 // Typed/formatted notes
        SUMMARY,               // Chapter summaries
        FORMULA_SHEET,         // Important formulas
        PREVIOUS_YEAR_SOLUTIONS, // Solved papers
        REFERENCE_MATERIAL,    // Additional study material
        LAB_MANUAL,           // Lab notes/manuals
        PROJECT_REPORT        // Project documentation
    }
}