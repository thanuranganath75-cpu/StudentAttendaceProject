package com.example.attendance;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.*;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
@Route(value="timetable",layout=MainLayout.class) @PageTitle("Timetable")
public class TimetableView extends VerticalLayout implements BeforeEnterObserver {
 private final AuthService auth; private final TimetableService service; private final SubjectService subjects; private final StudentService students; private final Grid<TimetableSlot> grid=new Grid<>();
 public TimetableView(TimetableService service,SubjectService subjects,StudentService students,AuthService auth){this.service=service;this.subjects=subjects;this.students=students;this.auth=auth;setPadding(true);setSpacing(true);setWidthFull();
  H1 title=new H1("Class Timetable");
  if(auth.isAdmin()){
   ComboBox<Subject> subject=new ComboBox<>("Subject");subject.setItems(subjects.all());subject.setItemLabelGenerator(Subject::toString);
   ComboBox<DayOfWeek> day=new ComboBox<>("Day");day.setItems(DayOfWeek.values());day.setItemLabelGenerator(d->d.getDisplayName(TextStyle.FULL,Locale.ENGLISH));
   TimePicker start=new TimePicker("Start time"),end=new TimePicker("End time");TextField room=new TextField("Room");
   Button add=new Button("Add timetable slot",e->{try{service.save(new TimetableSlot(subject.getValue(),day.getValue(),start.getValue(),end.getValue(),room.getValue()));Notification.show("Timetable slot saved.");refresh();}catch(Exception ex){Notification.show(ex.getMessage());}});
   add(new HorizontalLayout(subject,day,start,end,room,add));
  }
  grid.addColumn(s->s.getDayOfWeek().getDisplayName(TextStyle.FULL,Locale.ENGLISH)).setHeader("Day");grid.addColumn(s->s.getSubject().getCode()).setHeader("Code");grid.addColumn(s->s.getSubject().getName()).setHeader("Subject");grid.addColumn(s->s.getSubject().getTeacherUsername()).setHeader("Teacher");grid.addColumn(s->s.getStartTime().toString()).setHeader("Start");grid.addColumn(s->s.getEndTime().toString()).setHeader("End");grid.addColumn(TimetableSlot::getRoom).setHeader("Room");
  if(auth.isAdmin())grid.addComponentColumn(s->new Button("Delete",e->{service.delete(s.getId());refresh();})).setHeader("Action");grid.setWidthFull();add(title,new Paragraph(auth.isAdmin()?"Create and manage class periods.":"Your scheduled classes."),grid);refresh();
 }
 private void refresh(){List<TimetableSlot> rows=service.all();if("FACULTY".equals(auth.currentRole()))rows=rows.stream().filter(s->s.getSubject().getTeacherUsername().equalsIgnoreCase(auth.currentUsername())).toList();else if("STUDENT".equals(auth.currentRole())){Student st=students.getAllStudents().stream().filter(s->auth.currentUsername().equalsIgnoreCase(s.getLoginUsername())).findFirst().orElse(null);if(st==null)rows=List.of();else rows=rows.stream().filter(s->s.getSubject().getBranch().equalsIgnoreCase(st.getBranch())&&s.getSubject().getSemester()==st.getSemester()).toList();}grid.setItems(rows);}
 @Override public void beforeEnter(BeforeEnterEvent e){if(!auth.isLoggedIn())e.forwardTo(LoginView.class);}
}
