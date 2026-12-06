package com.college.ecommerce.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonBackReference;
@Entity @Table(name="order_items")
@Getter @Setter @NoArgsConstructor
public class OrderItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long orderItemId;
 @ManyToOne(optional=false) @JoinColumn(name="order_id", nullable=false) @JsonBackReference private SalesOrder order;
 @ManyToOne(optional=false) @JoinColumn(name="product_id", nullable=false) private Product product;
 @Column(nullable=false) private Integer quantity;
 @Column(nullable=false, precision=12, scale=2) private BigDecimal unitPrice;
 @Column(nullable=false, precision=12, scale=2) private BigDecimal lineTotal;
}
