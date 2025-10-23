package vn.edu.phamngocthach.scheduler.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "schedule_entry")
public class ScheduleEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id")
    private Long classId; // Thay thế Class object

    @Column(name = "subject_id")
    private Long subjectId; // Thay thế Subject object

    @Column(name = "teacher_id")
    private Long teacherId; // Thay thế Teacher object

    @Column(name = "room_id")
    private Long roomId; // Thay thế Room object

    @Column(name = "timeslot_id")
    private Long timeslotId; // Thay thế Timeslot object

    @Column(name = "week_start")
    private LocalDate weekStart;

    @Lob
    private String note;

    private Boolean locked = false;

    // Getters and Setters
}
