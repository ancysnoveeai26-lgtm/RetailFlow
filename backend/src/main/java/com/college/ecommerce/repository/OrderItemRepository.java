package com.college.ecommerce.repository;
import com.college.ecommerce.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
 boolean existsByProduct_ProductId(Long productId);
}
