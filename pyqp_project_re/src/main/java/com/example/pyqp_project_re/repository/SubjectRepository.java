package com.example.pyqp_project_re.repository;

import com.example.pyqp_project_re.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    
    // Find by course code (unique)
    Optional<Subject> findByCourseCode(String courseCode);
    
    // Check if course code exists
    boolean existsByCourseCode(String courseCode);
    
    // Find subjects by semester
    List<Subject> findBySemester(Integer semester);
    
    // Find subjects by department
    List<Subject> findByDepartment(String department);
    
    // Find subjects by semester and department
    List<Subject> findBySemesterAndDepartment(Integer semester, String department);
    
    // Search subjects by name (case-insensitive)
    @Query("SELECT s FROM Subject s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Subject> searchByName(@Param("keyword") String keyword);
    
    // Search subjects by name or course code
    @Query("SELECT s FROM Subject s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(s.courseCode) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Subject> searchByNameOrCourseCode(@Param("keyword") String keyword);
    
    // Get all semesters (distinct)
    @Query("SELECT DISTINCT s.semester FROM Subject s ORDER BY s.semester")
    List<Integer> findAllSemesters();
    
    // Get all departments (distinct)
    @Query("SELECT DISTINCT s.department FROM Subject s ORDER BY s.department")
    List<String> findAllDepartments();
}