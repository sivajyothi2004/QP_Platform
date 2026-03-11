package com.example.pyqp_project_re.service;

import com.example.pyqp_project_re.dto.request.SolutionRequest;
import com.example.pyqp_project_re.dto.response.SolutionResponse;
import com.example.pyqp_project_re.entity.QuestionPaper;
import com.example.pyqp_project_re.entity.Solution;
import com.example.pyqp_project_re.entity.User;
import com.example.pyqp_project_re.exception.BadRequestException;
import com.example.pyqp_project_re.exception.ResourceNotFoundException;
import com.example.pyqp_project_re.repository.QuestionPaperRepository;
import com.example.pyqp_project_re.repository.SolutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SolutionService {
    
    private final SolutionRepository solutionRepository;
    private final QuestionPaperRepository questionPaperRepository;
    private final FileStorageService fileStorageService;
    private final AuthService authService;
    private final LikeService likeService;
    
    /**
     * Add new solution
     */
    @Transactional
    public SolutionResponse addSolution(SolutionRequest request, MultipartFile imageFile) {
        // Get current user
        User currentUser = authService.getCurrentUser();
        
        // Get question paper
        QuestionPaper questionPaper = questionPaperRepository.findById(request.getQuestionPaperId())
                .orElseThrow(() -> new ResourceNotFoundException("Question Paper", "id", request.getQuestionPaperId()));
        
        // Validate solution content
        validateSolutionContent(request, imageFile);
        
        // Create solution
        Solution solution = new Solution();
        solution.setTextContent(request.getTextContent());
        solution.setVideoUrl(request.getVideoUrl());
        solution.setSolutionType(request.getSolutionType());
        solution.setLikeCount(0);
        solution.setDislikeCount(0);
        solution.setApproved(true); // Auto-approve solutions (can be changed to false)
        solution.setQuestionPaper(questionPaper);
        solution.setAuthor(currentUser);
        
        // Upload image if provided
        if (imageFile != null && !imageFile.isEmpty()) {
            Map<String, String> uploadResult = fileStorageService.uploadFile(imageFile, "solutions");
            solution.setImageUrl(uploadResult.get("url"));
            solution.setImagePublicId(uploadResult.get("publicId"));
        }
        
        solution = solutionRepository.save(solution);
        
        return SolutionResponse.fromEntity(solution);
    }
    
    /**
     * Validate solution content based on type
     */
    private void validateSolutionContent(SolutionRequest request, MultipartFile imageFile) {
        switch (request.getSolutionType()) {
            case TEXT:
                if (request.getTextContent() == null || request.getTextContent().trim().isEmpty()) {
                    throw new BadRequestException("Text content is required for TEXT solution");
                }
                break;
            case IMAGE:
                if (imageFile == null || imageFile.isEmpty()) {
                    throw new BadRequestException("Image file is required for IMAGE solution");
                }
                break;
            case VIDEO:
                if (request.getVideoUrl() == null || request.getVideoUrl().trim().isEmpty()) {
                    throw new BadRequestException("Video URL is required for VIDEO solution");
                }
                break;
            case MIXED:
                // At least one content type required
                if ((request.getTextContent() == null || request.getTextContent().trim().isEmpty()) &&
                    (imageFile == null || imageFile.isEmpty()) &&
                    (request.getVideoUrl() == null || request.getVideoUrl().trim().isEmpty())) {
                    throw new BadRequestException("At least one content type is required for MIXED solution");
                }
                break;
        }
    }
    
    /**
     * Get solutions by question paper
     */
    @Transactional(readOnly = true)
    public List<SolutionResponse> getSolutionsByPaper(Long questionPaperId) {
        return solutionRepository.findByQuestionPaperIdAndApproved(questionPaperId, true).stream()
                .map(solution -> {
                    String userVote = likeService.getUserVote(solution.getId());
                    return SolutionResponse.fromEntityWithVote(solution, userVote);
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get solution by ID
     */
    @Transactional(readOnly = true)
    public SolutionResponse getSolutionById(Long id) {
        Solution solution = solutionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solution", "id", id));
        
        String userVote = likeService.getUserVote(id);
        return SolutionResponse.fromEntityWithVote(solution, userVote);
    }
    
    /**
     * Get top solutions by paper (sorted by likes)
     */
    @Transactional(readOnly = true)
    public List<SolutionResponse> getTopSolutionsByPaper(Long questionPaperId) {
        return solutionRepository.findTopSolutionsByPaper(questionPaperId).stream()
                .map(SolutionResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get my solutions
     */
    @Transactional(readOnly = true)
    public List<SolutionResponse> getMySolutions() {
        User currentUser = authService.getCurrentUser();
        return solutionRepository.findByAuthorId(currentUser.getId()).stream()
                .map(SolutionResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Update solution (owner only)
     */
    @Transactional
    public SolutionResponse updateSolution(Long id, SolutionRequest request) {
        Solution solution = solutionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solution", "id", id));
        
        // Check ownership
        User currentUser = authService.getCurrentUser();
        if (!solution.getAuthor().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only update your own solutions");
        }
        
        // Update fields
        solution.setTextContent(request.getTextContent());
        solution.setVideoUrl(request.getVideoUrl());
        solution.setSolutionType(request.getSolutionType());
        
        solution = solutionRepository.save(solution);
        return SolutionResponse.fromEntity(solution);
    }
    
    /**
     * Delete solution (owner or admin)
     */
    @Transactional
    public void deleteSolution(Long id) {
        Solution solution = solutionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solution", "id", id));
        
        // Check ownership or admin
        User currentUser = authService.getCurrentUser();
        if (!solution.getAuthor().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.ADMIN) {
            throw new BadRequestException("You can only delete your own solutions");
        }
        
        // Delete image from Cloudinary if exists
        if (solution.getImagePublicId() != null) {
            fileStorageService.deleteFile(solution.getImagePublicId());
        }
        
        solutionRepository.delete(solution);
    }
    
    /**
     * Get unapproved solutions (Admin only)
     */
    @Transactional(readOnly = true)
    public List<SolutionResponse> getUnapprovedSolutions() {
        return solutionRepository.findByApproved(false).stream()
                .map(SolutionResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Approve solution (Admin only)
     */
    @Transactional
    public SolutionResponse approveSolution(Long id) {
        Solution solution = solutionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solution", "id", id));
        
        solution.setApproved(true);
        solution = solutionRepository.save(solution);
        
        return SolutionResponse.fromEntity(solution);
    }
}