package com.example.pyqp_project_re.repository;

import com.example.pyqp_project_re.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    
    // Find like by user and solution
    Optional<Like> findByUserIdAndSolutionId(Long userId, Long solutionId);
    
    // Check if user has liked/disliked a solution
    boolean existsByUserIdAndSolutionId(Long userId, Long solutionId);
    
    // Count likes for a solution
    long countBySolutionIdAndType(Long solutionId, Like.LikeType type);
    
    // Delete by user and solution
    void deleteByUserIdAndSolutionId(Long userId, Long solutionId);
}