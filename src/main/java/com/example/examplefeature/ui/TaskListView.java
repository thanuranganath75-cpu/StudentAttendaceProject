package com.example.examplefeature.ui;

import com.example.base.ui.ViewTitle;
import com.example.examplefeature.Task;
import com.example.examplefeature.TaskService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Optional;

import static com.vaadin.flow.spring.data.VaadinSpringDataHelpers.toSpringPageRequest;

@Route("")
@PageTitle("Task List")
@Menu(order = 0, icon = "icons/clipboard-check.svg", title = "Task List")

public class TaskListView extends VerticalLayout {

    private final TaskService taskService;

    private final TextField description;
    private final DatePicker dueDate;
    private final Button createBtn;
    private final Grid<Task> taskGrid;

    public TaskListView(TaskService taskService) {

        this.taskService = taskService;

        // Description field
        description = new TextField();
        description.setPlaceholder("What do you want to do?");
        description.setAriaLabel("Task description");
        description.setMaxLength(Task.DESCRIPTION_MAX_LENGTH);
        description.setMinWidth("15em");

        // Due date field
        dueDate = new DatePicker();
        dueDate.setPlaceholder("Due date");
        dueDate.setAriaLabel("Due date");

        // Create button
        createBtn = new Button("Create", event -> createTask());
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        // Toolbar
        HorizontalLayout toolbar = new HorizontalLayout();

        toolbar.add(
                new ViewTitle("Task List"),
                description,
                dueDate,
                createBtn
        );

        toolbar.setFlexGrow(1, description);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setWrap(true);

        // Date formatters
        DateTimeFormatter dateTimeFormatter =
                DateTimeFormatter
                        .ofLocalizedDateTime(FormatStyle.MEDIUM)
                        .withLocale(getLocale())
                        .withZone(ZoneId.systemDefault());

        DateTimeFormatter dateFormatter =
                DateTimeFormatter
                        .ofLocalizedDate(FormatStyle.MEDIUM)
                        .withLocale(getLocale());

        // Task grid
        taskGrid = new Grid<>(Task.class, false);

        taskGrid.setItems(query ->
                taskService.list(toSpringPageRequest(query)).stream()
        );

        taskGrid.addColumn(Task::getDescription)
                .setHeader("Description");

        taskGrid.addColumn(task ->
                Optional.ofNullable(task.getDueDate())
                        .map(dateFormatter::format)
                        .orElse("Never")
        ).setHeader("Due Date");

        taskGrid.addColumn(task ->
                dateTimeFormatter.format(task.getCreationDate())
        ).setHeader("Creation Date");

        taskGrid.setEmptyStateText("You have no tasks to complete.");

        taskGrid.setSizeFull();

        // Layout settings
        setSizeFull();

        add(toolbar, taskGrid);

    }

    // Create a new task
    private void createTask() {

        if (description.getValue() == null ||
                description.getValue().isBlank()) {

            description.setInvalid(true);
            description.setErrorMessage("Description is required");

            return;
        }

        description.setInvalid(false);

        try {

            taskService.createTask(
                    description.getValue(),
                    dueDate.getValue()
            );

            // Refresh task grid
            taskGrid.getDataProvider().refreshAll();

            // Clear input fields
            description.clear();
            dueDate.clear();

            Notification notification =
                    Notification.show("Task added successfully!");

            notification.addThemeVariants(
                    NotificationVariant.LUMO_SUCCESS
            );

        } catch (Exception e) {

            Notification.show(
                    "Unable to create task: " + e.getMessage()
            );

        }
    }
}