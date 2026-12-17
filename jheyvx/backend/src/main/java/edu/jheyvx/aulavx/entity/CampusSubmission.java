package edu.jheyvx.aulavx.entity;
import jakarta.persistence.*;
@Entity @Table(name="campus_submissions",uniqueConstraints=@UniqueConstraint(columnNames={"activityId","studentId"}))
public class CampusSubmission {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="activityId",nullable=false) public Long activityId;
 @Column(name="studentId",nullable=false) public Long studentId;
 @Column(length=6000) public String answer;
 public Integer score;
 public Integer total;
 @Column(length=1200) public String feedback;
 @Column(nullable=false) public java.time.Instant submittedAt=java.time.Instant.now();
}