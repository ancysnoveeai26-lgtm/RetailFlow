package com.college.ecommerce.controller;
import com.college.ecommerce.entity.*;
import com.college.ecommerce.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/products")
public class ProductController {
 private final ProductRepository repo; private final CategoryRepository categories; private final OrderItemRepository items;
 public ProductController(ProductRepository r,CategoryRepository c,OrderItemRepository i){repo=r;categories=c;items=i;}
 @GetMapping public List<Product> all(){return repo.findAll();}
 @GetMapping("/{id}") public Product one(@PathVariable Long id){return repo.findById(id).orElseThrow();}
 @PostMapping public ResponseEntity<Product> create(@Valid @RequestBody Product x){return ResponseEntity.status(201).body(saveCategory(x));}
 @PutMapping("/{id}") public Product update(@PathVariable Long id,@Valid @RequestBody Product x){x.setProductId(id);return saveCategory(x);}
 private Product saveCategory(Product x){if(x.getCategory()==null||x.getCategory().getCategoryId()==null)throw new IllegalArgumentException("category.categoryId is required"); x.setCategory(categories.findById(x.getCategory().getCategoryId()).orElseThrow()); return repo.save(x);}
 @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id){if(items.existsByProduct_ProductId(id))return ResponseEntity.status(409).body(Map.of("message","Product is used in order history and cannot be deleted"));repo.deleteById(id);return ResponseEntity.noContent().build();}
}
