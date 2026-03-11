package com.example.pyqp_project_re.repository;

import com.example.pyqp_project_re.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    // Find comments by solution
    List<Comment> findBySolutionId(Long solutionId);
    
    // Find comments by solution (ordered by creation date)
    @Query("SELECT c FROM Comment c WHERE c.solution.id = :solutionId ORDER BY c.createdAt ASC")
    List<Comment> findBySolutionIdOrderByCreatedAt(Long solutionId);
    
    // Find comments by user
    List<Comment> findByUserId(Long userId);
    
    // Find top-level comments (no parent)
    List<Comment> findBySolutionIdAndParentCommentIsNull(Long solutionId);
    
    // Find replies to a comment
    List<Comment> findByParentCommentId(Long parentCommentId);
    
    // Count comments by solution
    long countBySolutionId(Long solutionId);
}