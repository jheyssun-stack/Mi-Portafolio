package edu.jheyvx.aulavx.entity;
import jakarta.persistence.*;
@Entity @Table(name="payment_attempts")
public class PaymentAttempt {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true,length=100) public String purchaseKey;
 @Column(nullable=false) public Long studentId;
 @Column(nullable=false) public Long courseId;
 @Column(nullable=false) public int amount;
 @Column(nullable=false,length=20) public String status;
 @Column(length=100) public String chargeId;
 @Column(length=20) public String method;
 @Column(length=100) public String reference;

 @Column(nullable=false) public java.time.Instant createdAt=java.time.Instant.now();
}