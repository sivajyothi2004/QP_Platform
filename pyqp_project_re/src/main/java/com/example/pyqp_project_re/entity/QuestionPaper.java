package com.example.pyqp_project_re.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "question_papers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionPaper {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(name = "academic_year", nullable = false)
    private String academicYear; // e.g., "2023-2024"
    
    @Enumerated(EnumType.STRING)
    @Column(name = "exam_type", nullable = false)
    private ExamType examType;
    
    @Column(name = "file_url", nullable = false)
    private String fileUrl; // Cloudinary URL
    
    @Column(name = "file_public_id")
    private String filePublicId; // Cloudinary public ID for deletion
    
    @Column(name = "file_type")
    private String fileType; // PDF, IMAGE
    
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
    
    @OneToMany(mappedBy = "questionPaper", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Solution> solutions = new ArrayList<>();
    
    // Enums
    public enum ExamType {
        CAT_1,      // Continuous Assessment Test 1
        CAT_2,      // Continuous Assessment Test 2
        FAT         // Final Assessment Test
    }
}