package com.example.attendance;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

@Route(value = "reports", layout = MainLayout.class)
@PageTitle("Attendance Reports")
public class AttendanceReportView extends VerticalLayout implements BeforeEnterObserver {

    private final AuthService auth;

    private final StudentService studentService;
    private final AttendanceService attendanceService;
    private final ReportExportService exportService;

    private final Grid<ReportRow> grid =
            new Grid<>();

    private final H3 summary = new H3();

    public AttendanceReportView(
            StudentService studentService,
            AttendanceService attendanceService, AuthService auth, ReportExportService exportService) {

        this.studentService = studentService;
        this.auth = auth;
        this.attendanceService = attendanceService;
        this.exportService = exportService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 heading =
                new H1("Student Attendance Reports");

        Span description =
                new Span(
                        "View attendance percentage and identify students below 75%."
                );

        grid.addColumn(row -> row.student.getName())
                .setHeader("Student Name");

        grid.addColumn(row -> row.student.getUsn())
                .setHeader("USN");

        grid.addColumn(row -> row.student.getBranch())
                .setHeader("Branch");

        grid.addColumn(row -> row.totalDays)
                .setHeader("Total Days");

        grid.addColumn(row -> row.presentDays)
                .setHeader("Present Days");

        grid.addColumn(row -> row.absentDays)
                .setHeader("Absent Days");

        grid.addColumn(row ->
                String.format("%.1f%%", row.percentage))
                .setHeader("Attendance Percentage");

        grid.addComponentColumn(row -> {

            Span status = new Span(row.status);

            if (row.status.equals("Low Attendance")) {

                status.getStyle()
                        .set("color", "red")
                        .set("font-weight", "bold");

            } else if (row.status.equals("Good Attendance")) {

                status.getStyle()
                        .set("color", "green")
                        .set("font-weight", "bold");

            } else {

                status.getStyle()
                        .set("color", "gray");
            }

            return status;

        }).setHeader("Attendance Status");

        grid.setWidthFull();
        grid.setHeight("450px");

        Button excel = new Button("Export Excel", e -> download(true));
        Button pdf = new Button("Export PDF", e -> download(false));
        excel.getStyle().set("background", "#15803d").set("color", "white");
        pdf.getStyle().set("background", "#b91c1c").set("color", "white");
        add(heading, description, summary, new com.vaadin.flow.component.orderedlayout.HorizontalLayout(excel, pdf), grid);

        loadReports();
    }

    private void download(boolean excel) {
        try {
            byte[] bytes = excel ? exportService.excel(studentService.getAllStudents(), attendanceService)
                                 : exportService.pdf(studentService.getAllStudents(), attendanceService);
            String filename = excel ? "attendance-report.xlsx" : "attendance-report.pdf";
            String mime = excel ? "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" : "application/pdf";
            StreamResource resource = new StreamResource(filename, () -> new java.io.ByteArrayInputStream(bytes));
            resource.setContentType(mime);
            Anchor link = new Anchor(resource, "Download report"); link.getElement().setAttribute("download", true);
            add(link); link.getElement().callJsFunction("click");
        } catch (Exception ex) { com.vaadin.flow.component.notification.Notification.show("Could not export report: " + ex.getMessage()); }
    }

    private void loadReports() {

        List<Student> students =
                studentService.getAllStudents();

        List<ReportRow> reportRows =
                new ArrayList<>();

        int lowAttendance = 0;

        for (Student student : students) {

            List<Attendance> records =
                    attendanceService.getStudentAttendance(student);

            long totalDays = records.size();

            long presentDays = records.stream()
                    .filter(a ->
                            "Present".equalsIgnoreCase(a.getStatus()))
                    .count();

            long absentDays = records.stream()
                    .filter(a ->
                            "Absent".equalsIgnoreCase(a.getStatus()))
                    .count();

            double percentage =
                    totalDays == 0
                            ? 0.0
                            : presentDays * 100.0 / totalDays;

            String status;

            if (totalDays == 0) {

                status = "Not Marked";

            } else if (percentage < 75) {

                status = "Low Attendance";
                lowAttendance++;

            } else {

                status = "Good Attendance";
            }

            reportRows.add(
                    new ReportRow(
                            student,
                            totalDays,
                            presentDays,
                            absentDays,
                            percentage,
                            status
                    )
            );
        }

        grid.setItems(reportRows);

        summary.setText(
                "Total Students: " + students.size()
                        + " | Students Below 75%: " + lowAttendance
        );
    }

    private static class ReportRow {

        private final Student student;
        private final long totalDays;
        private final long presentDays;
        private final long absentDays;
        private final double percentage;
        private final String status;

        ReportRow(
                Student student,
                long totalDays,
                long presentDays,
                long absentDays,
                double percentage,
                String status) {

            this.student = student;
            this.totalDays = totalDays;
            this.presentDays = presentDays;
            this.absentDays = absentDays;
            this.percentage = percentage;
            this.status = status;
        }
    }

    @Override public void beforeEnter(BeforeEnterEvent event) {
        if (!auth.isLoggedIn()) event.forwardTo(LoginView.class);
        else if (!auth.isAdmin()) event.forwardTo("attendance");
    }
}
