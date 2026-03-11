package com.example.pyqp_project_re.dto.response;

import com.example.pyqp_project_re.entity.Note;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteResponse {
    
    private Long id;
    private String title;
    private String description;
    private String noteType;
    private String fileUrl;
    private String fileType;
    private Long fileSize;
    private Long downloadCount;
    private Long viewCount;
    private Boolean approved;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Subject info
    private Long subjectId;
    private String subjectName;
    private String courseCode;
    
    // Uploader info
    private Long uploaderId;
    private String uploaderName;
    private String uploaderEmail;
    
    public static NoteResponse fromEntity(Note note) {
        return NoteResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .description(note.getDescription())
                .noteType(note.getNoteType().name())
                .fileUrl(note.getFileUrl())
                .fileType(note.getFileType())
                .fileSize(note.getFileSize())
                .downloadCount(note.getDownloadCount())
                .viewCount(note.getViewCount())
                .approved(note.getApproved())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .subjectId(note.getSubject().getId())
                .subjectName(note.getSubject().getName())
                .courseCode(note.getSubject().getCourseCode())
                .uploaderId(note.getUploader().getId())
                .uploaderName(note.getUploader().getName())
                .uploaderEmail(note.getUploader().getEmail())
                .build();
    }
}