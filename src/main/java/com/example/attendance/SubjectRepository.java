package com.example.attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SubjectRepository extends JpaRepository<Subject,Long> {
 List<Subject> findByTeacherUsernameIgnoreCase(String username);
 List<Subject> findByBranchIgnoreCaseAndSemester(String branch,int semester);
}
