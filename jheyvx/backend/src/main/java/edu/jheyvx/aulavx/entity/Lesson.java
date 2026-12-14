package edu.jheyvx.aulavx.entity;

import jakarta.persistence.*;

@Entity
@Table(name="lessons",uniqueConstraints=@UniqueConstraint(columnNames={"course_id","title"}))
public class Lesson {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="course_id",nullable=false) public Long courseId;
    @Column(nullable=false,length=140) public String title;
    @Column(nullable=false,length=6000) public String content;
}
