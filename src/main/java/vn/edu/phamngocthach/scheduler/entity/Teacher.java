package vn.edu.phamngocthach.scheduler.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "teacher")
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullname;

    @Column(name = "display_name")
    private String displayName;

    private String department;

    @Lob
    private String note;

    // Getters and Setters
}
