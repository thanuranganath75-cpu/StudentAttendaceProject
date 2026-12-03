package com.example.attendance;

import jakarta.persistence.*;

@Entity
@Table(name="subjects", uniqueConstraints=@UniqueConstraint(columnNames={"code"}))
public class Subject {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=30) private String code;
    @Column(nullable=false, length=120) private String name;
    @Column(nullable=false, length=80) private String teacherUsername;
    private String branch;
    private int semester;
    public Subject() {}
    public Subject(String code,String name,String teacherUsername,String branch,int semester){this.code=code;this.name=name;this.teacherUsername=teacherUsername;this.branch=branch;this.semester=semester;}
    public Long getId(){return id;} public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getTeacherUsername(){return teacherUsername;} public void setTeacherUsername(String v){teacherUsername=v;}
    public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
    public int getSemester(){return semester;} public void setSemester(int v){semester=v;}
    @Override public String toString(){return code+" - "+name;}
}
