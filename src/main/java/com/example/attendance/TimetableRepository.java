package com.example.attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.DayOfWeek;
import java.util.List;
public interface TimetableRepository extends JpaRepository<TimetableSlot,Long> {
 List<TimetableSlot> findByDayOfWeekOrderByStartTime(DayOfWeek day);
 List<TimetableSlot> findBySubjectTeacherUsernameIgnoreCaseAndDayOfWeekOrderByStartTime(String username,DayOfWeek day);
 List<TimetableSlot> findBySubjectBranchIgnoreCaseAndSubjectSemesterAndDayOfWeekOrderByStartTime(String branch,int semester,DayOfWeek day);
}
