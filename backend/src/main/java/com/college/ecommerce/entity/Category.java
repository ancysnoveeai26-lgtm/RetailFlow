package com.college.ecommerce.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
@Entity @Table(name="categories")
@Getter @Setter @NoArgsConstructor
public class Category {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long categoryId;
 @NotBlank @Column(nullable=false, unique=true) private String categoryName;
 private String description;
 @Column(nullable=false) private Boolean active=true;
}
