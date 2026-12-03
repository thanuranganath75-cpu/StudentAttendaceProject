package com.example.attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface AttendanceRepository extends JpaRepository<Attendance,Long> {
 List<Attendance> findByStudent(Student student);
 List<Attendance> findByStudentAndSubject(Student student,Subject subject);
 Optional<Attendance> findByStudentAndSubjectAndDate(Student student,Subject subject,LocalDate date);
 List<Attendance> findBySubjectAndDate(Subject subject,LocalDate date);
 List<Attendance> findByDate(LocalDate date);
}
