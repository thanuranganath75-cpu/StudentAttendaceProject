package com.example.attendance;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Register a student and prevent duplicate USN
    public Student saveStudent(Student student) {

        String usn = student.getUsn().trim().toUpperCase();

        Student existingStudent = studentRepository
                .findByUsn(usn)
                .orElse(null);

        if (existingStudent != null &&
                (student.getId() == null ||
                !existingStudent.getId().equals(student.getId()))) {

            throw new IllegalArgumentException(
                    "A student with this USN already exists!");
        }

        student.setUsn(usn);

        return studentRepository.save(student);
    }

    // Get all registered students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // Find student using USN
    public Student getStudentByUsn(String usn) {
        return studentRepository.findByUsn(usn.trim().toUpperCase())
                .orElse(null);
    }

    // Delete student using ID
    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }
}