package com.example.attendance;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.List;
@Service public class TimetableService {
 private final TimetableRepository repo;
 public TimetableService(TimetableRepository repo){this.repo=repo;}
 public List<TimetableSlot> all(){return repo.findAll().stream().sorted(java.util.Comparator.comparing(TimetableSlot::getDayOfWeek).thenComparing(TimetableSlot::getStartTime)).toList();}
 public List<TimetableSlot> forTeacher(String u,DayOfWeek d){return repo.findBySubjectTeacherUsernameIgnoreCaseAndDayOfWeekOrderByStartTime(u,d);}
 public List<TimetableSlot> forStudent(Student s,DayOfWeek d){return repo.findBySubjectBranchIgnoreCaseAndSubjectSemesterAndDayOfWeekOrderByStartTime(s.getBranch(),s.getSemester(),d);}
 public TimetableSlot save(TimetableSlot s){if(s.getSubject()==null||s.getDayOfWeek()==null||s.getStartTime()==null||s.getEndTime()==null||!s.getEndTime().isAfter(s.getStartTime()))throw new IllegalArgumentException("Select subject, day and valid start/end times.");return repo.save(s);}
 public void delete(Long id){repo.deleteById(id);}
 public boolean canMarkNow(Subject subject,LocalDate date,LocalTime now){return repo.findByDayOfWeekOrderByStartTime(date.getDayOfWeek()).stream().anyMatch(slot->slot.getSubject().getId().equals(subject.getId())&&!now.isBefore(slot.getStartTime())&&!now.isAfter(slot.getStartTime().plusMinutes(10)));}
}
