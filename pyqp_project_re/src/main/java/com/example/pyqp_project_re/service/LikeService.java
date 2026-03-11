package com.example.pyqp_project_re.service;

import com.example.pyqp_project_re.entity.Like;
import com.example.pyqp_project_re.entity.Solution;
import com.example.pyqp_project_re.entity.User;
import com.example.pyqp_project_re.exception.BadRequestException;
import com.example.pyqp_project_re.exception.ResourceNotFoundException;
import com.example.pyqp_project_re.repository.LikeRepository;
import com.example.pyqp_project_re.repository.SolutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeService {
    
    private final LikeRepository likeRepository;
    private final SolutionRepository solutionRepository;
    private final AuthService authService;
    
    /**
     * Toggle like on a solution
     */
    @Transactional
    public String toggleLike(Long solutionId) {
        User currentUser = authService.getCurrentUser();
        Solution solution = solutionRepository.findById(solutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Solution", "id", solutionId));
        
        Optional<Like> existingLike = likeRepository.findByUserIdAndSolutionId(currentUser.getId(), solutionId);
        
        if (existingLike.isPresent()) {
            Like like = existingLike.get();
            
            if (like.getType() == Like.LikeType.LIKE) {
                // Already liked - remove like
                likeRepository.delete(like);
                solution.setLikeCount(solution.getLikeCount() - 1);
                solutionRepository.save(solution);
                return "Like removed";
            } else {
                // Was dislike - change to like
                likeRepository.delete(like);
                solution.setDislikeCount(solution.getDislikeCount() - 1);
                
                Like newLike = new Like();
                newLike.setUser(currentUser);
                newLike.setSolution(solution);
                newLike.setType(Like.LikeType.LIKE);
                likeRepository.save(newLike);
                
                solution.setLikeCount(solution.getLikeCount() + 1);
                solutionRepository.save(solution);
                return "Changed to like";
            }
        } else {
            // No previous vote - add like
            Like newLike = new Like();
            newLike.setUser(currentUser);
            newLike.setSolution(solution);
            newLike.setType(Like.LikeType.LIKE);
            likeRepository.save(newLike);
            
            solution.setLikeCount(solution.getLikeCount() + 1);
            solutionRepository.save(solution);
            return "Liked";
        }
    }
    
    /**
     * Toggle dislike on a solution
     */
    @Transactional
    public String toggleDislike(Long solutionId) {
        User currentUser = authService.getCurrentUser();
        Solution solution = solutionRepository.findById(solutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Solution", "id", solutionId));
        
        Optional<Like> existingLike = likeRepository.findByUserIdAndSolutionId(currentUser.getId(), solutionId);
        
        if (existingLike.isPresent()) {
            Like like = existingLike.get();
            
            if (like.getType() == Like.LikeType.DISLIKE) {
                // Already disliked - remove dislike
                likeRepository.delete(like);
                solution.setDislikeCount(solution.getDislikeCount() - 1);
                solutionRepository.save(solution);
                return "Dislike removed";
            } else {
                // Was like - change to dislike
                likeRepository.delete(like);
                solution.setLikeCount(solution.getLikeCount() - 1);
                
                Like newDislike = new Like();
                newDislike.setUser(currentUser);
                newDislike.setSolution(solution);
                newDislike.setType(Like.LikeType.DISLIKE);
                likeRepository.save(newDislike);
                
                solution.setDislikeCount(solution.getDislikeCount() + 1);
                solutionRepository.save(solution);
                return "Changed to dislike";
            }
        } else {
            // No previous vote - add dislike
            Like newDislike = new Like();
            newDislike.setUser(currentUser);
            newDislike.setSolution(solution);
            newDislike.setType(Like.LikeType.DISLIKE);
            likeRepository.save(newDislike);
            
            solution.setDislikeCount(solution.getDislikeCount() + 1);
            solutionRepository.save(solution);
            return "Disliked";
        }
    }
    
    /**
     * Remove vote (like or dislike)
     */
    @Transactional
    public void removeVote(Long solutionId) {
        User currentUser = authService.getCurrentUser();
        Solution solution = solutionRepository.findById(solutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Solution", "id", solutionId));
        
        Optional<Like> existingLike = likeRepository.findByUserIdAndSolutionId(currentUser.getId(), solutionId);
        
        if (existingLike.isPresent()) {
            Like like = existingLike.get();
            
            if (like.getType() == Like.LikeType.LIKE) {
                solution.setLikeCount(solution.getLikeCount() - 1);
            } else {
                solution.setDislikeCount(solution.getDislikeCount() - 1);
            }
            
            likeRepository.delete(like);
            solutionRepository.save(solution);
        }
    }
    
    /**
     * Get user's vote on a solution
     */
    @Transactional(readOnly = true)
    public String getUserVote(Long solutionId) {
        try {
            User currentUser = authService.getCurrentUser();
            Optional<Like> like = likeRepository.findByUserIdAndSolutionId(currentUser.getId(), solutionId);
            
            if (like.isPresent()) {
                return like.get().getType().name();
            }
            return null;
        } catch (Exception e) {
            // User not authenticated
            return null;
        }
    }
}