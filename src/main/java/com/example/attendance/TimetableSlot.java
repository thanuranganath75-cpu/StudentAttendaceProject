package com.example.attendance;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity @Table(name="timetable_slots")
public class TimetableSlot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Subject subject;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private DayOfWeek dayOfWeek;
    @Column(nullable=false) private LocalTime startTime;
    @Column(nullable=false) private LocalTime endTime;
    private String room;
    public TimetableSlot() {}
    public TimetableSlot(Subject subject,DayOfWeek day,LocalTime start,LocalTime end,String room){this.subject=subject;this.dayOfWeek=day;this.startTime=start;this.endTime=end;this.room=room;}
    public Long getId(){return id;} public Subject getSubject(){return subject;} public void setSubject(Subject v){subject=v;}
    public DayOfWeek getDayOfWeek(){return dayOfWeek;} public void setDayOfWeek(DayOfWeek v){dayOfWeek=v;}
    public LocalTime getStartTime(){return startTime;} public void setStartTime(LocalTime v){startTime=v;}
    public LocalTime getEndTime(){return endTime;} public void setEndTime(LocalTime v){endTime=v;}
    public String getRoom(){return room;} public void setRoom(String v){room=v;}
}
