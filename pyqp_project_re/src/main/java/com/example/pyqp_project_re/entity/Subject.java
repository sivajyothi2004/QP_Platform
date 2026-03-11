package com.example.pyqp_project_re.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "subjects")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Subject {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "course_code", nullable = false, unique = true)
    private String courseCode;
    
    @Column(nullable = false)
    private Integer semester;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private String department;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Relationships
    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL)
    private List<QuestionPaper> questionPapers = new ArrayList<>();
    
    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL)
    private List<Note> notes = new ArrayList<>();
}