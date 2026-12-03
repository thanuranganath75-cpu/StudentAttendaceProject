package com.example.attendance;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import java.util.List;
@Route(value="subjects",layout=MainLayout.class) @PageTitle("Manage Subjects")
public class SubjectManagementView extends VerticalLayout implements BeforeEnterObserver {
 private final AuthService auth; private final SubjectService service; private final Grid<Subject> grid=new Grid<>();
 public SubjectManagementView(SubjectService service,AuthService auth){this.service=service;this.auth=auth;setPadding(true);setSpacing(true);setWidthFull();
  H1 title=new H1("Subject Management"); TextField code=new TextField("Subject code"),name=new TextField("Subject name"),branch=new TextField("Branch");
  ComboBox<String> teacher=new ComboBox<>("Teacher username"); teacher.setItems(auth.getAccounts().stream().filter(a->"FACULTY".equals(a.getRole())&&a.isEnabled()).map(UserAccount::getUsername).toList());
  ComboBox<Integer> semester=new ComboBox<>("Semester");semester.setItems(1,2,3,4,5,6,7,8);
  Button save=new Button("Add subject",e->{try{service.save(new Subject(code.getValue(),name.getValue(),teacher.getValue(),branch.getValue(),semester.getValue()==null?0:semester.getValue()));Notification.show("Subject saved.");code.clear();name.clear();branch.clear();teacher.clear();semester.clear();refresh();}catch(Exception ex){Notification.show(ex.getMessage());}});
  grid.addColumn(Subject::getCode).setHeader("Code");grid.addColumn(Subject::getName).setHeader("Subject");grid.addColumn(Subject::getTeacherUsername).setHeader("Assigned teacher");grid.addColumn(Subject::getBranch).setHeader("Branch");grid.addColumn(Subject::getSemester).setHeader("Semester");
  grid.addComponentColumn(s->new Button("Delete",e->{service.delete(s.getId());refresh();})).setHeader("Action");grid.setWidthFull();
  add(title,new Paragraph("Assign each subject to one faculty login. Teachers can mark attendance only for their assigned subjects."),new HorizontalLayout(code,name,teacher),new HorizontalLayout(branch,semester,save),grid);refresh();
 }
 private void refresh(){grid.setItems(service.all());}
 @Override public void beforeEnter(BeforeEnterEvent e){if(!auth.isLoggedIn())e.forwardTo(LoginView.class);else if(!auth.isAdmin())e.forwardTo("attendance");}
}
