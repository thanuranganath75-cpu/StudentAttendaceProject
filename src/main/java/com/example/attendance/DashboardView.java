package com.example.attendance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

import java.time.LocalDate;
import java.util.List;

@Route(value = "attendance", layout = MainLayout.class)
@PageTitle("Attendance Dashboard")
public class DashboardView extends VerticalLayout implements BeforeEnterObserver {

    private final AuthService auth;

    public DashboardView(
            StudentService students,
            AttendanceService attendance,
            AuthService auth) {

        this.auth = auth;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 heading = new H1("Attendance Dashboard");

        Paragraph subtitle = new Paragraph(
                "A quick overview of student attendance for today."
        );
        subtitle.getStyle().set("color", "#64748b");

        int total = students.getAllStudents().size();

        List<Attendance> records =
                attendance.getAttendanceByDate(LocalDate.now());

        long present = records.stream()
                .filter(a -> "Present".equalsIgnoreCase(a.getStatus()))
                .count();

        long absent = records.stream()
                .filter(a -> "Absent".equalsIgnoreCase(a.getStatus()))
                .count();

        double rate = records.isEmpty()
                ? 0
                : present * 100.0 / records.size();

        HorizontalLayout cards = new HorizontalLayout(
                card("Total students", String.valueOf(total), "#1d4ed8"),
                card("Present today", String.valueOf(present), "#15803d"),
                card("Absent today", String.valueOf(absent), "#dc2626"),
                card("Today's attendance",
                        String.format("%.1f%%", rate), "#7c3aed")
        );

        cards.setWidthFull();

        cards.setFlexGrow(
                1,
                cards.getChildren().toArray(Component[]::new)
        );

        // Corrected FlexWrap reference
        cards.setFlexWrap(FlexComponent.FlexWrap.WRAP);

        H2 chartTitle = new H2("Today's attendance overview");

        Div barTrack = new Div();
        barTrack.getStyle()
                .set("height", "18px")
                .set("width", "100%")
                .set("background", "#fee2e2")
                .set("border-radius", "20px")
                .set("overflow", "hidden");

        Div barPresent = new Div();
        barPresent.getStyle()
                .set("height", "100%")
                .set("width", String.format("%.2f%%", rate))
                .set("background",
                        "linear-gradient(90deg,#16a34a,#4ade80)")
                .set("border-radius", "20px");

        barTrack.add(barPresent);

        HorizontalLayout legend = new HorizontalLayout(
                new Span("● Present: " + present),
                new Span("● Absent: " + absent),
                new Span("● Not marked: " +
                        Math.max(0, total - records.size()))
        );

        legend.setSpacing(true);

        Div chartPanel = new Div(
                chartTitle,
                barTrack,
                legend
        );

        chartPanel.getStyle()
                .set("background", "white")
                .set("padding", "24px")
                .set("border-radius", "16px")
                .set("box-shadow",
                        "0 6px 24px rgba(15,23,42,.06)")
                .set("width", "100%");

        add(heading, subtitle, cards, chartPanel);
    }

    private Div card(String label, String value, String color) {

        H2 number = new H2(value);

        number.getStyle()
                .set("margin", "8px 0 0")
                .set("font-size", "30px")
                .set("color", color);

        Span caption = new Span(label);

        caption.getStyle()
                .set("color", "#64748b")
                .set("font-size", "14px");

        Div box = new Div(caption, number);

        box.getStyle()
                .set("background", "white")
                .set("padding", "22px")
                .set("border-radius", "16px")
                .set("box-shadow",
                        "0 6px 24px rgba(15,23,42,.06)")
                .set("min-width", "170px")
                .set("flex", "1");

        return box;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        if (!auth.isLoggedIn()) {
            event.forwardTo(LoginView.class);
        } else if ("STUDENT".equals(auth.currentRole())) {
            event.forwardTo("mark-attendance");
        }
    }
}