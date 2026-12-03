package com.example.attendance;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Locale;

@Route(value = "register", layout = MainLayout.class)
@PageTitle("Student Registration")
public class StudentRegistrationView extends VerticalLayout implements BeforeEnterObserver {

    private final AuthService auth;

    private final StudentService studentService;

    private final TextField name =
            new TextField("Student Name");

    private final TextField usn =
            new TextField("USN");

    private final ComboBox<String> branch =
            new ComboBox<>("Branch");

    private final ComboBox<Integer> semester =
            new ComboBox<>("Semester");

    private final TextField loginUsername = new TextField("Student login username");
    private final com.vaadin.flow.component.textfield.PasswordField loginPassword = new com.vaadin.flow.component.textfield.PasswordField("Initial password");

    private final TextField search =
            new TextField("Search Students");

    private final Grid<Student> grid = new Grid<>();

    private Student editingStudent;

    public StudentRegistrationView(
            StudentService studentService, AuthService auth) {

        this.studentService = studentService;
        this.auth = auth;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 heading = new H1("Student Registration");

        name.setPlaceholder("Enter student name");
        name.setWidth("350px");

        loginUsername.setPlaceholder("e.g. 4gw23ai001");
        loginPassword.setPlaceholder("At least 8 characters");
        loginUsername.setWidth("350px"); loginPassword.setWidth("350px");
        usn.setPlaceholder("Enter university seat number");
        usn.setWidth("350px");

        branch.setItems(
                "Artificial Intelligence and Data Science",
                "Computer Science",
                "Information Science",
                "Electronics and Communication"
        );

        branch.setWidth("350px");

        semester.setItems(1, 2, 3, 4, 5, 6, 7, 8);
        semester.setWidth("350px");

        Button registerButton =
                new Button("Register Student");

        Button clearButton =
                new Button("Clear");

        registerButton.addClickListener(event -> saveStudent());

        clearButton.addClickListener(event -> clearForm());

        HorizontalLayout buttons =
                new HorizontalLayout(
                        registerButton,
                        clearButton
                );

        search.setPlaceholder(
                "Search by name, USN or branch"
        );
        search.setWidth("350px");

        // Student table
        grid.addColumn(Student::getName)
                .setHeader("Student Name");

        grid.addColumn(Student::getUsn)
                .setHeader("USN");

        grid.addColumn(Student::getBranch)
                .setHeader("Branch");

        grid.addColumn(Student::getSemester)
                .setHeader("Semester");

        grid.addComponentColumn(student -> {

            Button editButton = new Button(
                    "Edit",
                    event -> editStudent(student)
            );

            Button deleteButton = new Button(
                    "Delete",
                    event -> deleteStudent(student)
            );

            return new HorizontalLayout(
                    editButton,
                    deleteButton
            );

        }).setHeader("Actions");

        grid.setWidthFull();
        grid.setHeight("350px");

        search.addValueChangeListener(
                event -> refreshGrid()
        );

        H1 tableHeading =
                new H1("Registered Students");

        add(
                heading,
                name,
                usn,
                loginUsername, loginPassword,
                branch,
                semester,
                buttons,
                search,
                tableHeading,
                grid
        );

        refreshGrid();
    }

    private void saveStudent() {

        if (name.isEmpty() || usn.isEmpty()
                || branch.isEmpty() || semester.isEmpty()) {

            Notification.show("Please fill all fields");
            return;
        }

        String studentUsn = usn.getValue().trim();

        if (studentUsn.isEmpty()
                || name.getValue().trim().isEmpty()) {
            Notification.show("Name and USN cannot be empty");
            return;
        }

        Student existing =
                studentService.getStudentByUsn(studentUsn);

        if (existing != null &&
                (editingStudent == null ||
                 !existing.getId().equals(editingStudent.getId()))) {

            Notification.show("This USN is already registered");
            return;
        }

        Student student;

        boolean isNew = editingStudent == null;
        if (isNew) {
            if (loginUsername.isEmpty() || loginPassword.isEmpty()) { Notification.show("Enter a student login username and initial password."); return; }
            if (auth.findAccount(loginUsername.getValue().trim()) != null) { Notification.show("That login username already exists."); return; }
        }

        if (isNew) {
            student = new Student();
        } else {
            student = editingStudent;
        }

        student.setName(name.getValue().trim());
        student.setUsn(studentUsn);
        student.setBranch(branch.getValue());
        student.setSemester(semester.getValue());
        if (isNew) {
            auth.createAccount(loginUsername.getValue().trim(), loginPassword.getValue(), "STUDENT");
            student.setLoginUsername(loginUsername.getValue().trim());
        }
        studentService.saveStudent(student);

        Notification.show(
                isNew
                        ? "Student registered successfully!"
                        : "Student updated successfully!"
        );

        clearForm();
        refreshGrid();
    }

    private void editStudent(Student student) {

        editingStudent = student;

        name.setValue(student.getName());
        usn.setValue(student.getUsn());
        branch.setValue(student.getBranch());
        semester.setValue(student.getSemester());

        Notification.show(
                "Edit details and click Register Student"
        );
    }

    private void deleteStudent(Student student) {

        studentService.deleteStudent(student.getId());

        Notification.show("Student deleted successfully");

        clearForm();
        refreshGrid();
    }

    private void clearForm() {

        name.clear();
        usn.clear();
        branch.clear();
        semester.clear();
        loginUsername.clear(); loginPassword.clear();

        editingStudent = null;
    }

    private void refreshGrid() {

        List<Student> students =
                studentService.getAllStudents();

        String keyword = search.getValue();

        if (keyword != null && !keyword.trim().isEmpty()) {

            String value =
                    keyword.trim().toLowerCase(Locale.ROOT);

            students = students.stream()
                    .filter(student ->
                            student.getName().toLowerCase(Locale.ROOT)
                                    .contains(value)
                            || student.getUsn().toLowerCase(Locale.ROOT)
                                    .contains(value)
                            || student.getBranch().toLowerCase(Locale.ROOT)
                                    .contains(value)
                    )
                    .toList();
        }

        grid.setItems(students);
    }

    @Override public void beforeEnter(BeforeEnterEvent event) {
        if (!auth.isLoggedIn()) event.forwardTo(LoginView.class);
        else if (!auth.isAdmin()) event.forwardTo("attendance");
    }
}
