package com.college.ecommerce.controller;
import com.college.ecommerce.entity.Category;
import com.college.ecommerce.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/categories")
public class CategoryController {
 private final CategoryRepository repo; public CategoryController(CategoryRepository r){repo=r;}
 @GetMapping public List<Category> all(){return repo.findAll();}
 @GetMapping("/{id}") public Category one(@PathVariable Long id){return repo.findById(id).orElseThrow();}
 @PostMapping public Category create(@Valid @RequestBody Category x){return repo.save(x);}
 @PutMapping("/{id}") public Category update(@PathVariable Long id,@Valid @RequestBody Category x){x.setCategoryId(id);return repo.save(x);}
 @DeleteMapping("/{id}") public void delete(@PathVariable Long id){repo.deleteById(id);}
}
