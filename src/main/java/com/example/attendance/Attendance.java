package com.example.attendance;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="attendance_records", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","subject_id","date"}))
public class Attendance {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="student_id",nullable=false) private Student student;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="subject_id",nullable=false) private Subject subject;
 @Column(nullable=false) private LocalDate date;
 @Column(nullable=false,length=10) private String status;
 public Attendance(){}
 public Attendance(Student student,Subject subject,LocalDate date,String status){this.student=student;this.subject=subject;this.date=date;this.status=status;}
 public Long getId(){return id;} public Student getStudent(){return student;} public void setStudent(Student v){student=v;}
 public Subject getSubject(){return subject;} public void setSubject(Subject v){subject=v;}
 public LocalDate getDate(){return date;} public void setDate(LocalDate v){date=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
