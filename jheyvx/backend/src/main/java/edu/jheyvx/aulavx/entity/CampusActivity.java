package edu.jheyvx.aulavx.entity;
import jakarta.persistence.*;
@Entity @Table(name="campus_activities")
public class CampusActivity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long courseId;
 @Column(nullable=false,length=20) public String type;
 @Column(nullable=false,length=140) public String title;
 @Column(nullable=false,length=6000) public String description;
 @Column(length=500) public String meetingUrl;
 public java.time.Instant dueAt;
 @Lob @Column(columnDefinition="TEXT") public String questionsJson;
 @Column(nullable=false) public boolean published;
}