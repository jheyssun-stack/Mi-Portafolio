package edu.jheyvx.aulavx.entity;

import jakarta.persistence.*;

@Entity
@Table(name="lesson_completion", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","lesson_id"}))
public class Completion {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="student_id",nullable=false) public Long studentId;
    @Column(name="lesson_id",nullable=false) public Long lessonId;
}
