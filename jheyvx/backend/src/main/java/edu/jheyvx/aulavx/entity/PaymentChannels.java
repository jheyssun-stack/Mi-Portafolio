package edu.jheyvx.aulavx.entity;
import jakarta.persistence.*;
@Entity @Table(name="payment_channels")
public class PaymentChannels {
 @Id public Long id=1L;
 @Column(length=140) public String payee="";
 @Column(length=30) public String yapeNumber="";
 @Column(length=30) public String plinNumber="";
 @Column(columnDefinition="MEDIUMTEXT") public String yapeQr="";
 @Column(columnDefinition="MEDIUMTEXT") public String plinQr="";
}