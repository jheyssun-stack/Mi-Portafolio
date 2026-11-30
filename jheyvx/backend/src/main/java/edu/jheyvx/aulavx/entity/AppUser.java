package edu.jheyvx.aulavx.entity;
import jakarta.persistence.*;
@Entity @Table(name="users") public class AppUser {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;@Column(nullable=false,unique=true,length=150) public String email;@Column(name="full_name",nullable=false,length=140) public String fullName;@Column(name="password_hash",nullable=false,length=100) public String passwordHash;@Enumerated(EnumType.STRING) @Column(nullable=false,length=20) public Role role;@Column(nullable=false) public boolean active=true;public enum Role{ADMIN,TEACHER,STUDENT}}
