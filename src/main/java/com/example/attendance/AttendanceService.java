package com.example.attendance;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
@Service public class AttendanceService {
 private final AttendanceRepository repo;
 public AttendanceService(AttendanceRepository repo){this.repo=repo;}
 public Attendance markAttendance(Student student,Subject subject,LocalDate date,String status){
  if(!"Present".equals(status)&&!"Absent".equals(status))throw new IllegalArgumentException("Attendance must be Present or Absent.");
  Attendance a=repo.findByStudentAndSubjectAndDate(student,subject,date).orElse(new Attendance(student,subject,date,status));
  a.setStudent(student);a.setSubject(subject);a.setDate(date);a.setStatus(status);return repo.save(a);
 }
 public List<Attendance> getAttendanceByDate(LocalDate date){return repo.findByDate(date);}
 public List<Attendance> getAttendanceBySubjectAndDate(Subject subject,LocalDate date){return repo.findBySubjectAndDate(subject,date);}
 public List<Attendance> getStudentAttendance(Student student){return repo.findByStudent(student);}
 public List<Attendance> getStudentAttendance(Student student,Subject subject){return repo.findByStudentAndSubject(student,subject);}
 public double getAttendancePercentage(Student student){List<Attendance> r=getStudentAttendance(student);return r.isEmpty()?0:r.stream().filter(a->"Present".equalsIgnoreCase(a.getStatus())).count()*100.0/r.size();}
 public double getAttendancePercentage(Student student,Subject subject){List<Attendance> r=getStudentAttendance(student,subject);return r.isEmpty()?0:r.stream().filter(a->"Present".equalsIgnoreCase(a.getStatus())).count()*100.0/r.size();}
}
