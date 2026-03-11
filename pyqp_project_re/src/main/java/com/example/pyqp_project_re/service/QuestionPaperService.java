package com.example.pyqp_project_re.service;

import com.example.pyqp_project_re.dto.request.QuestionPaperRequest;
import com.example.pyqp_project_re.dto.response.QuestionPaperResponse;
import com.example.pyqp_project_re.entity.QuestionPaper;
import com.example.pyqp_project_re.entity.Subject;
import com.example.pyqp_project_re.entity.User;
import com.example.pyqp_project_re.exception.BadRequestException;
import com.example.pyqp_project_re.exception.ResourceNotFoundException;
import com.example.pyqp_project_re.repository.QuestionPaperRepository;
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
public class QuestionPaperService {
    
    private final QuestionPaperRepository questionPaperRepository;
    private final SubjectRepository subjectRepository;
    private final FileStorageService fileStorageService;
    private final AuthService authService;
    
    /**
     * Upload new question paper
     */
    @Transactional
    public QuestionPaperResponse uploadQuestionPaper(QuestionPaperRequest request, MultipartFile file) {
        // Get current user
        User currentUser = authService.getCurrentUser();
        
        // Get subject
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject", "id", request.getSubjectId()));
        
        // Upload file to Cloudinary
        Map<String, String> uploadResult = fileStorageService.uploadFile(file, "question-papers");
        
        // Create question paper
        QuestionPaper paper = new QuestionPaper();
        paper.setTitle(request.getTitle());
        paper.setAcademicYear(request.getAcademicYear());
        paper.setExamType(request.getExamType());
        paper.setFileUrl(uploadResult.get("url"));
        paper.setFilePublicId(uploadResult.get("publicId"));
        paper.setFileType(fileStorageService.getFileType(file));
        paper.setViewCount(0L);
        paper.setApproved(false); // Requires admin approval
        paper.setSubject(subject);
        paper.setUploader(currentUser);
        
        paper = questionPaperRepository.save(paper);
        
        return QuestionPaperResponse.fromEntity(paper);
    }
    
    /**
     * Get all approved question papers
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getAllApprovedPapers() {
        return questionPaperRepository.findByApproved(true).stream()
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get question paper by ID
     */
    @Transactional
    public QuestionPaperResponse getPaperById(Long id) {
        QuestionPaper paper = questionPaperRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question Paper", "id", id));
        
        // Increment view count
        paper.setViewCount(paper.getViewCount() + 1);
        questionPaperRepository.save(paper);
        
        return QuestionPaperResponse.fromEntity(paper);
    }
    
    /**
     * Get papers by subject
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getPapersBySubject(Long subjectId) {
        return questionPaperRepository.findBySubjectIdAndApproved(subjectId, true).stream()
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get papers by exam type
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getPapersByExamType(QuestionPaper.ExamType examType) {
        return questionPaperRepository.findByExamTypeAndApproved(examType, true).stream()
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get papers by subject and exam type
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getPapersBySubjectAndExamType(Long subjectId, QuestionPaper.ExamType examType) {
        return questionPaperRepository.findBySubjectIdAndExamTypeAndApproved(subjectId, examType, true).stream()
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get papers by academic year
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getPapersByAcademicYear(String academicYear) {
        return questionPaperRepository.findByAcademicYear(academicYear).stream()
                .filter(QuestionPaper::getApproved)
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get papers by subject and academic year
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getPapersBySubjectAndYear(Long subjectId, String academicYear) {
        return questionPaperRepository.findBySubjectIdAndAcademicYearAndApproved(subjectId, academicYear, true).stream()
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get my uploaded papers
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getMyPapers() {
        User currentUser = authService.getCurrentUser();
        return questionPaperRepository.findByUploaderId(currentUser.getId()).stream()
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Search papers
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> searchPapers(String keyword) {
        return questionPaperRepository.searchByTitle(keyword).stream()
                .filter(QuestionPaper::getApproved)
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all academic years
     */
    @Transactional(readOnly = true)
    public List<String> getAllAcademicYears() {
        return questionPaperRepository.findAllAcademicYears();
    }
    
    /**
     * Update paper (owner only)
     */
    @Transactional
    public QuestionPaperResponse updatePaper(Long id, QuestionPaperRequest request) {
        QuestionPaper paper = questionPaperRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question Paper", "id", id));
        
        // Check ownership
        User currentUser = authService.getCurrentUser();
        if (!paper.getUploader().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only update your own question papers");
        }
        
        // Update fields
        paper.setTitle(request.getTitle());
        paper.setAcademicYear(request.getAcademicYear());
        paper.setExamType(request.getExamType());
        
        // If subject changed
        if (!paper.getSubject().getId().equals(request.getSubjectId())) {
            Subject newSubject = subjectRepository.findById(request.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject", "id", request.getSubjectId()));
            paper.setSubject(newSubject);
        }
        
        paper = questionPaperRepository.save(paper);
        return QuestionPaperResponse.fromEntity(paper);
    }
    
    /**
     * Delete paper (owner or admin)
     */
    @Transactional
    public void deletePaper(Long id) {
        QuestionPaper paper = questionPaperRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question Paper", "id", id));
        
        // Check ownership or admin
        User currentUser = authService.getCurrentUser();
        if (!paper.getUploader().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.ADMIN) {
            throw new BadRequestException("You can only delete your own question papers");
        }
        
        // Delete file from Cloudinary
        if (paper.getFilePublicId() != null) {
            fileStorageService.deleteFile(paper.getFilePublicId());
        }
        
        questionPaperRepository.delete(paper);
    }
    
    /**
     * Get unapproved papers (Admin only)
     */
    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getUnapprovedPapers() {
        return questionPaperRepository.findByApproved(false).stream()
                .map(QuestionPaperResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Approve paper (Admin only)
     */
    @Transactional
    public QuestionPaperResponse approvePaper(Long id) {
        QuestionPaper paper = questionPaperRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question Paper", "id", id));
        
        paper.setApproved(true);
        paper = questionPaperRepository.save(paper);
        
        return QuestionPaperResponse.fromEntity(paper);
    }
}