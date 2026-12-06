
package com.college.ecommerce.controller;

import com.college.ecommerce.dto.*;
import com.college.ecommerce.entity.*;
import com.college.ecommerce.repository.*;
import com.college.ecommerce.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final SalesOrderRepository repo;
    private final OrderService service;

    public OrderController(SalesOrderRepository r, OrderService s) {
        repo = r;
        service = s;
    }

    @GetMapping
    public List<SalesOrder> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public SalesOrder one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow();
    }

    @PostMapping
    public ResponseEntity<SalesOrder> create(
            @Valid @RequestBody OrderRequest req) {
        return ResponseEntity.status(201).body(service.create(req));
    }

    @PostMapping("/{id}/items")
    public SalesOrder addItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest req) {
        return service.addItem(id, req);
    }

    @PutMapping("/items/{itemId}")
    public OrderItem updateItem(
            @PathVariable Long itemId,
            @Valid @RequestBody ItemRequest req) {
        return service.updateItem(itemId, req);
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long itemId) {
        service.deleteItem(itemId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    public SalesOrder status(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest req) {
        return service.changeStatus(id, req.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
