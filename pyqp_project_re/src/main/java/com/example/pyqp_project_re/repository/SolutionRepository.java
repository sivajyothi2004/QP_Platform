package com.example.pyqp_project_re.repository;

import com.example.pyqp_project_re.entity.Solution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolutionRepository extends JpaRepository<Solution, Long> {
    
    // Find solutions by question paper
    List<Solution> findByQuestionPaperId(Long questionPaperId);
    
    // Find approved solutions by question paper
    List<Solution> findByQuestionPaperIdAndApproved(Long questionPaperId, Boolean approved);
    
    // Find solutions by author
    List<Solution> findByAuthorId(Long authorId);
    
    // Find unapproved solutions (for admin)
    List<Solution> findByApproved(Boolean approved);
    
    // Find solutions by type
    List<Solution> findBySolutionType(Solution.SolutionType solutionType);
    
    // Find approved solutions by question paper ordered by likes
    @Query("SELECT s FROM Solution s WHERE s.questionPaper.id = :paperId AND s.approved = true ORDER BY s.likeCount DESC")
    List<Solution> findTopSolutionsByPaper(Long paperId);
    
    // Count solutions by question paper
    long countByQuestionPaperId(Long questionPaperId);
    
    // Count approved solutions by question paper
    long countByQuestionPaperIdAndApproved(Long questionPaperId, Boolean approved);
}