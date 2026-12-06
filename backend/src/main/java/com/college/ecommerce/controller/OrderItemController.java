package com.college.ecommerce.controller;
import com.college.ecommerce.dto.ItemRequest;
import com.college.ecommerce.entity.OrderItem;
import com.college.ecommerce.repository.OrderItemRepository;
import com.college.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/order-items")
public class OrderItemController {
 private final OrderItemRepository repo; private final OrderService service;
 public OrderItemController(OrderItemRepository r,OrderService s){repo=r;service=s;}
 @GetMapping public java.util.List<OrderItem> all(){return repo.findAll();}
 @PutMapping("/{id}") public OrderItem update(@PathVariable Long id,@Valid @RequestBody ItemRequest req){return service.updateItem(id,req);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.deleteItem(id);return ResponseEntity.noContent().build();}
}
