Student Attendance Management System

A Java-based web application designed to simplify and manage student attendance digitally. The system provides role-based access for administrators, faculty members and students, with subject-wise attendance management.

About the Project

The Student Attendance Management System is a web application developed to reduce manual attendance work and make attendance records easier to manage.

Administrators can manage students, faculty members and subjects. Faculty members can manage attendance for their assigned subjects, while students can view their own attendance records.

The project is built using Java, Spring Boot and Vaadin, with database support for storing application data.

Key Features

- Role-Based Login: Separate access for administrators, faculty members and students.
- Student Management: Register and manage student information.
- Faculty Management: Manage faculty accounts and subject assignments.
- Subject-Wise Attendance: Organize attendance records separately for each subject.
- Faculty Attendance Access: Faculty members can manage attendance for their assigned subjects.
- Student Attendance View: Students can view their attendance records and subject-wise attendance percentage.
- Timetable Management: Manage and view class schedules.
- Attendance Reports: View attendance records and generate reports.
- Database Integration: Store student, faculty, subject and attendance information.

Technologies Used

Technology| Purpose
Java| Core programming language
Spring Boot| Backend application framework
Vaadin Flow| Web user interface
PostgreSQL| Database for hosted environments
H2 Database| Local development database
Maven| Project build and dependency management
Git and GitHub| Version control and source code management
Visual Studio Code| Development environment

Application Roles

1. Administrator

- Manage student accounts.
- Manage faculty accounts.
- Manage subjects.
- Assign faculty members to subjects.
- Manage the timetable.
- View attendance information.

2. Faculty

- Log in using faculty credentials.
- Access assigned subjects.
- Mark and manage attendance for assigned subjects.
- View attendance records.

3. Student

- Log in using student credentials.
- View personal attendance records.
- Check subject-wise attendance percentage.
- View the timetable.

Getting Started

Follow these steps to run the project on your computer.

Prerequisites

Install the following:

- Java Development Kit (JDK)
- Visual Studio Code
- Git
- Maven (optional if using the included Maven Wrapper)

Installation

1. Clone the repository

git clone https://github.com/thanuranganath75-cpu/StudentAttendanceProject.git

2. Open the project folder

cd StudentAttendanceProject

3. Run the application on Windows

.\mvnw.cmd spring-boot:run

4. Open the application

Open your browser and visit:

http://localhost:8082

The application will run locally if the database configuration and application startup are successful.

Database Configuration

The project supports:

- H2 Database: For local development.
- PostgreSQL: For hosted or production environments.

Project Objective

The main objective of this project is to provide a centralized digital attendance management system that:

- Reduces manual attendance recording.
- Improves attendance record organization.
- Provides subject-wise attendance tracking.
- Supports different user roles.
- Makes attendance information easier to access.

Future Enhancements

- Email notifications for attendance updates.
- Advanced attendance analytics and dashboards.
- Improved report generation.
- Attendance trend visualization.
- Additional security and account management features.

Repository

GitHub: https://github.com/thanuranganath75-cpu/StudentAttendanceProject

Author

Thanushree N R

Artificial Intelligence and Data Science Engineering Student

License

This project is developed for educational and academic purposes.