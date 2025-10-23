package vn.edu.phamngocthach.scheduler.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "room_status")
public class RoomStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id")
    private Long roomId; // Thay thế Room object

    private LocalDate date;

    @Column(name = "timeslot_id")
    private Long timeslotId; // Thay thế Timeslot object

    private String status;

    @Lob
    private String note;

    // Getters and Setters
}
