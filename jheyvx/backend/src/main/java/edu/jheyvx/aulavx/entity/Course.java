package edu.jheyvx.aulavx.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="courses") public class Course{@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;@Column(nullable=false,unique=true,length=24) public String code;@Column(nullable=false,length=140) public String name;@Column(length=600) public String description;@Column(nullable=false) public int credits;@Column(nullable=false) public boolean active=true;@Column(name="is_free",nullable=false) public boolean free=true;@Column(nullable=false,precision=10,scale=2) public BigDecimal price=BigDecimal.ZERO;}
