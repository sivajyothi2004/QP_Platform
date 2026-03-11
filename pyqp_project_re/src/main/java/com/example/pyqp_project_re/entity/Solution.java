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
@Table(name = "solutions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Solution {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT")
    private String textContent; // Rich text explanation
    
    @Column(name = "image_url")
    private String imageUrl; // Cloudinary URL for images
    
    @Column(name = "image_public_id")
    private String imagePublicId; // For Cloudinary deletion
    
    @Column(name = "video_url")
    private String videoUrl; // YouTube/Drive link
    
    @Enumerated(EnumType.STRING)
    @Column(name = "solution_type", nullable = false)
    private SolutionType solutionType;
    
    @Column(name = "like_count")
    private Integer likeCount = 0;
    
    @Column(name = "dislike_count")
    private Integer dislikeCount = 0;
    
    @Column(nullable = false)
    private Boolean approved = true; // Can be moderated later
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_paper_id", nullable = false)
    private QuestionPaper questionPaper;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;
    
    @OneToMany(mappedBy = "solution", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();
    
    @OneToMany(mappedBy = "solution", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Like> likes = new ArrayList<>();
    
    // Enums
    public enum SolutionType {
        TEXT,
        IMAGE,
        VIDEO,
        MIXED // Text + Image or Text + Video
    }
}
