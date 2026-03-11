package com.example.pyqp_project_re.service;

import com.example.pyqp_project_re.dto.request.SubjectRequest;
import com.example.pyqp_project_re.dto.response.SubjectResponse;
import com.example.pyqp_project_re.entity.Subject;
import com.example.pyqp_project_re.exception.BadRequestException;
import com.example.pyqp_project_re.exception.ResourceNotFoundException;
import com.example.pyqp_project_re.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;

    /**
     * Create new subject
     */
    @Transactional
    public SubjectResponse createSubject(SubjectRequest request) {

        if (subjectRepository.existsByCourseCode(request.getCourseCode())) {
            throw new BadRequestException("Course code already exists: " + request.getCourseCode());
        }

        Subject subject = new Subject();

        subject.setName(request.getName());
        subject.setCourseCode(request.getCourseCode().toUpperCase());
        subject.setSemester(request.getSemester());
        subject.setDepartment(request.getDepartment());
        subject.setDescription(request.getDescription());

        subject = subjectRepository.save(subject);

        return SubjectResponse.fromEntityWithoutCounts(subject);
    }

    /**
     * Get all subjects
     */
    @Transactional(readOnly = true)
    public List<SubjectResponse> getAllSubjects() {

        return subjectRepository.findAll()
                .stream()
                .map(SubjectResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get subject by ID
     */
    @Transactional(readOnly = true)
    public SubjectResponse getSubjectById(Long id) {

        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject", "id", id));

        return SubjectResponse.fromEntity(subject);
    }

    /**
     * Get subject by course code
     */
    @Transactional(readOnly = true)
    public SubjectResponse getSubjectByCourseCode(String courseCode) {

        Subject subject = subjectRepository.findByCourseCode(courseCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Subject", "courseCode", courseCode));

        return SubjectResponse.fromEntity(subject);
    }

    /**
     * Get subjects by semester
     */
    @Transactional(readOnly = true)
    public List<SubjectResponse> getSubjectsBySemester(Integer semester) {

        return subjectRepository.findBySemester(semester)
                .stream()
                .map(SubjectResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get subjects by department
     */
    @Transactional(readOnly = true)
    public List<SubjectResponse> getSubjectsByDepartment(String department) {

        return subjectRepository.findByDepartment(department)
                .stream()
                .map(SubjectResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get subjects by semester and department
     */
    @Transactional(readOnly = true)
    public List<SubjectResponse> getSubjectsBySemesterAndDepartment(Integer semester, String department) {

        return subjectRepository.findBySemesterAndDepartment(semester, department)
                .stream()
                .map(SubjectResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Search subjects
     */
    @Transactional(readOnly = true)
    public List<SubjectResponse> searchSubjects(String keyword) {

        return subjectRepository.searchByNameOrCourseCode(keyword)
                .stream()
                .map(SubjectResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update subject
     */
    @Transactional
    public SubjectResponse updateSubject(Long id, SubjectRequest request) {

        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject", "id", id));

        if (!subject.getCourseCode().equalsIgnoreCase(request.getCourseCode())) {

            if (subjectRepository.existsByCourseCode(request.getCourseCode())) {
                throw new BadRequestException("Course code already exists: " + request.getCourseCode());
            }

            subject.setCourseCode(request.getCourseCode().toUpperCase());
        }

        subject.setName(request.getName());
        subject.setSemester(request.getSemester());
        subject.setDepartment(request.getDepartment());
        subject.setDescription(request.getDescription());

        subject = subjectRepository.save(subject);

        return SubjectResponse.fromEntity(subject);
    }

    /**
     * Delete subject
     */
    @Transactional
    public void deleteSubject(Long id) {

        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject", "id", id));

        if (!subject.getQuestionPapers().isEmpty()) {
            throw new BadRequestException("Cannot delete subject with existing question papers");
        }

        if (!subject.getNotes().isEmpty()) {
            throw new BadRequestException("Cannot delete subject with existing notes");
        }

        subjectRepository.delete(subject);
    }

    /**
     * Get all semesters
     */
    @Transactional(readOnly = true)
    public List<Integer> getAllSemesters() {
        return subjectRepository.findAllSemesters();
    }

    /**
     * Get all departments
     */
    @Transactional(readOnly = true)
    public List<String> getAllDepartments() {
        return subjectRepository.findAllDepartments();
    }

}