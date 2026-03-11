package com.example.pyqp_project_re.repository;

import com.example.pyqp_project_re.entity.QuestionPaper;
import com.example.pyqp_project_re.entity.QuestionPaper.ExamType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionPaperRepository extends JpaRepository<QuestionPaper, Long> {
    
    // Find all papers for a subject
    List<QuestionPaper> findBySubjectId(Long subjectId);
    
    // Find approved papers for a subject
    List<QuestionPaper> findBySubjectIdAndApproved(Long subjectId, Boolean approved);
    
    // Find papers by academic year
    List<QuestionPaper> findByAcademicYear(String academicYear);
    
    // Find papers by exam type
    List<QuestionPaper> findByExamType(ExamType examType);
    
    // Find approved papers by exam type
    List<QuestionPaper> findByExamTypeAndApproved(ExamType examType, Boolean approved);
    
    // Find papers by subject and exam type
    List<QuestionPaper> findBySubjectIdAndExamType(Long subjectId, ExamType examType);
    
    // Find approved papers by subject and exam type
    List<QuestionPaper> findBySubjectIdAndExamTypeAndApproved(Long subjectId, ExamType examType, Boolean approved);
    
    // Find papers by subject and academic year
    List<QuestionPaper> findBySubjectIdAndAcademicYear(Long subjectId, String academicYear);
    
    // Find approved papers by subject and academic year
    List<QuestionPaper> findBySubjectIdAndAcademicYearAndApproved(Long subjectId, String academicYear, Boolean approved);
    
    // Find papers by uploader
    List<QuestionPaper> findByUploaderId(Long uploaderId);
    
    // Find unapproved papers (for admin)
    List<QuestionPaper> findByApproved(Boolean approved);
    
    // Search papers by title
    @Query("SELECT qp FROM QuestionPaper qp WHERE LOWER(qp.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<QuestionPaper> searchByTitle(@Param("keyword") String keyword);
    
    // Get most viewed papers
    @Query("SELECT qp FROM QuestionPaper qp WHERE qp.approved = true ORDER BY qp.viewCount DESC")
    List<QuestionPaper> findTopViewedPapers();
    
    // Count papers by subject
    long countBySubjectId(Long subjectId);
    
    // Count approved papers by subject
    long countBySubjectIdAndApproved(Long subjectId, Boolean approved);
    
    // Get all unique academic years
    @Query("SELECT DISTINCT qp.academicYear FROM QuestionPaper qp ORDER BY qp.academicYear DESC")
    List<String> findAllAcademicYears();
}