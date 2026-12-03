package com.example.attendance;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String usn;

    private String name;

    private String branch;

    private int semester;

    @Column(unique = true, length = 80)
    private String loginUsername;

    @OneToMany(
        mappedBy = "student",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<Attendance> attendanceRecords =
            new ArrayList<>();

    public Student() {
    }

    public Student(String usn, String name,
                   String branch, int semester) {
        this.usn = usn;
        this.name = name;
        this.branch = branch;
        this.semester = semester;
    }

    public Long getId() {
        return id;
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getLoginUsername() { return loginUsername; }

    public void setLoginUsername(String loginUsername) { this.loginUsername = loginUsername; }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public List<Attendance> getAttendanceRecords() {
        return attendanceRecords;
    }
}