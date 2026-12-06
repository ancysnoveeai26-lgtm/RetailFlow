package com.college.ecommerce.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
@Entity @Table(name="customers")
@Getter @Setter @NoArgsConstructor
public class Customer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long customerId;
 @NotBlank @Column(nullable=false, unique=true) private String customerCode;
 @NotBlank @Column(nullable=false) private String fullName;
 private String email;
 private String phone;
 private String billingAddress;
 private String shippingAddress;
}
