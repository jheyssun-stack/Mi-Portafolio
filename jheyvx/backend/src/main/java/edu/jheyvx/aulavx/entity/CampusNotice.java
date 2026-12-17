package edu.jheyvx.aulavx.entity;
import jakarta.persistence.*;
@Entity @Table(name="campus_notices")
public class CampusNotice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=190) public String recipient;
 @Column(nullable=false,length=140) public String title;
 @Column(nullable=false,length=1200) public String message;
 @Column(nullable=false,length=30) public String type;
 @Column(length=500) public String link;
 @Column(nullable=false) public java.time.Instant createdAt=java.time.Instant.now();
 public java.time.Instant readAt;
}