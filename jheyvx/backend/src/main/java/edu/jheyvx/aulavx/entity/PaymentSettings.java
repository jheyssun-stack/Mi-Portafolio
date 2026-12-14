package edu.jheyvx.aulavx.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payment_settings")
public class PaymentSettings {
    @Id public Long id = 1L;
    @Column(nullable = false, length = 100) public String provider = "Pendiente de configurar";
    @Column(nullable = false, length = 140) public String payee = "";
    @Column(nullable = false, length = 300) public String instructions = "";
    @Column(name = "checkout_url", length = 500) public String checkoutUrl = "";
    @Column(name = "qr_image_url", nullable = false, length = 500) public String qrImageUrl = "";
}
