package vn.edu.phamngocthach.scheduler.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "class")
public class Class {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "old_name")
    private String oldName;

    private String address;

    @Lob
    private String note;

    // Getters and Setters
}
