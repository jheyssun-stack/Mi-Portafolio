package edu.jheyvx.aulavx.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(
        name = "uk_users_oauth_identity", columnNames = {"oauth_provider", "oauth_subject"}))
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false, unique = true, length = 150) public String email;
    @Column(name = "full_name", nullable = false, length = 140) public String fullName;
    @Column(name = "password_hash", nullable = false, length = 100) public String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) public Role role;
    @Column(nullable = false) public boolean active = true;
    @Column(name = "oauth_provider", length = 24) public String oauthProvider;
    @Column(name = "oauth_subject", length = 160) public String oauthSubject;

    public enum Role { ADMIN, TEACHER, STUDENT }
}
