package com.college.ecommerce.controller;
import com.college.ecommerce.entity.Customer;
import com.college.ecommerce.repository.CustomerRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/customers")
public class CustomerController {
 private final CustomerRepository repo; public CustomerController(CustomerRepository r){repo=r;}
 @GetMapping public List<Customer> all(){return repo.findAll();}
 @GetMapping("/{id}") public Customer one(@PathVariable Long id){return repo.findById(id).orElseThrow();}
 @PostMapping public Customer create(@Valid @RequestBody Customer x){return repo.save(x);}
 @PutMapping("/{id}") public Customer update(@PathVariable Long id,@Valid @RequestBody Customer x){x.setCustomerId(id);return repo.save(x);}
 @DeleteMapping("/{id}") public void delete(@PathVariable Long id){repo.deleteById(id);}
}
