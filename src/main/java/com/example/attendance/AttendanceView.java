package com.example.attendance;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.router.*;
import java.time.*;
import java.util.*;
@Route(value="mark-attendance",layout=MainLayout.class) @PageTitle("Attendance")
public class AttendanceView extends VerticalLayout implements BeforeEnterObserver {
 private final AuthService auth; private final StudentService students; private final AttendanceService attendance; private final SubjectService subjects; private final TimetableService timetable;
 private final Grid<AttendanceRow> grid=new Grid<>(); private final ComboBox<Subject> subjectBox=new ComboBox<>("Your assigned subject"); private final H3 info=new H3(); private final List<AttendanceRow> rows=new ArrayList<>();
 public AttendanceView(StudentService students,AttendanceService attendance,AuthService auth,SubjectService subjects,TimetableService timetable){this.students=students;this.attendance=attendance;this.auth=auth;this.subjects=subjects;this.timetable=timetable;setPadding(true);setSpacing(true);setWidthFull();add(new H1("Subject-wise Attendance"));
  if("STUDENT".equals(auth.currentRole())){showStudentAttendance();return;}
  if(!"FACULTY".equals(auth.currentRole())){add(new Paragraph("Attendance marking is available only to assigned subject teachers."));return;}
  subjectBox.setItems(subjects.forTeacher(auth.currentUsername()));subjectBox.setItemLabelGenerator(Subject::toString);subjectBox.setPlaceholder("Choose your subject");subjectBox.addValueChangeListener(e->load());
  grid.addColumn(r->r.student.getName()).setHeader("Student");grid.addColumn(r->r.student.getUsn()).setHeader("USN");grid.addColumn(r->r.student.getBranch()).setHeader("Branch");grid.addComponentColumn(r->r.status).setHeader("Mark Present / Absent");grid.setWidthFull();
  Button save=new Button("Save attendance",e->save());add(new Paragraph("You can mark attendance only for your assigned subject during the first 10 minutes after its scheduled start time."),subjectBox,info,grid,save);
 }
 private void showStudentAttendance(){Student student=students.getAllStudents().stream().filter(s->auth.currentUsername().equalsIgnoreCase(s.getLoginUsername())).findFirst().orElse(null);if(student==null){add(new Paragraph("Your student profile is not linked to this login. Contact the administrator."));return;}
  add(new H3("Welcome, "+student.getName()+" · "+student.getUsn()));Grid<Attendance> g=new Grid<>();g.addColumn(a->a.getSubject().getCode()).setHeader("Subject code");g.addColumn(a->a.getSubject().getName()).setHeader("Subject");g.addColumn(Attendance::getDate).setHeader("Date");g.addColumn(Attendance::getStatus).setHeader("Status");g.setWidthFull();g.setItems(attendance.getStudentAttendance(student));add(g,new H3("Subject-wise percentage"));
  Grid<SubjectSummary> summary=new Grid<>();summary.addColumn(s->s.subject.getCode()).setHeader("Code");summary.addColumn(s->s.subject.getName()).setHeader("Subject");summary.addColumn(s->s.total).setHeader("Classes marked");summary.addColumn(s->s.present).setHeader("Present");summary.addColumn(s->String.format(Locale.ROOT,"%.1f%%",s.percent)).setHeader("Attendance %");List<SubjectSummary> data=subjects.all().stream().filter(s->s.getBranch().equalsIgnoreCase(student.getBranch())&&s.getSemester()==student.getSemester()).map(s->{List<Attendance> a=attendance.getStudentAttendance(student,s);long p=a.stream().filter(x->"Present".equals(x.getStatus())).count();return new SubjectSummary(s,a.size(),p,a.isEmpty()?0:p*100.0/a.size());}).toList();summary.setItems(data);summary.setWidthFull();add(summary);
 }
 private void load(){Subject subject=subjectBox.getValue();rows.clear();if(subject==null){grid.setItems(rows);info.setText("");return;}if(!timetable.canMarkNow(subject,LocalDate.now(),LocalTime.now())){grid.setItems(rows);info.setText("Attendance is locked. It can be marked only during the first 10 minutes after the scheduled class start time.");return;}
  List<Student> classStudents=students.getAllStudents().stream().filter(s->s.getBranch().equalsIgnoreCase(subject.getBranch())&&s.getSemester()==subject.getSemester()).toList();Map<Long,String> old=new HashMap<>();attendance.getAttendanceBySubjectAndDate(subject,LocalDate.now()).forEach(a->old.put(a.getStudent().getId(),a.getStatus()));for(Student s:classStudents)rows.add(new AttendanceRow(s,old.get(s.getId())));grid.setItems(rows);info.setText("Date: "+LocalDate.now()+" · Students: "+rows.size());}
 private void save(){Subject subject=subjectBox.getValue();if(subject==null){Notification.show("Select a subject.");return;}if(!subjects.forTeacher(auth.currentUsername()).stream().anyMatch(s->s.getId().equals(subject.getId()))){Notification.show("You are not assigned to this subject.");return;}if(!timetable.canMarkNow(subject,LocalDate.now(),LocalTime.now())){Notification.show("Attendance window is closed for this subject.");return;}for(AttendanceRow r:rows){if(r.status.isEmpty()){Notification.show("Select attendance for every student.");return;}}for(AttendanceRow r:rows)attendance.markAttendance(r.student,subject,LocalDate.now(),r.status.getValue());Notification.show("Subject attendance saved.");load();}
 private static class AttendanceRow{final Student student;final ComboBox<String> status=new ComboBox<>();AttendanceRow(Student s,String previous){student=s;status.setItems("Present","Absent");status.setPlaceholder("Select");if(previous!=null)status.setValue(previous);}}
 private static class SubjectSummary{final Subject subject;final long total,present;final double percent;SubjectSummary(Subject s,long t,long p,double pc){subject=s;total=t;present=p;percent=pc;}}
 @Override public void beforeEnter(BeforeEnterEvent e){if(!auth.isLoggedIn())e.forwardTo(LoginView.class);}
}
