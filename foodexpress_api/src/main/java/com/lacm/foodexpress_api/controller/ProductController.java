package com.lacm.foodexpress_api.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;
import com.lacm.foodexpress_api.entity.Product;
import com.lacm.foodexpress_api.entity.Category;
import com.lacm.foodexpress_api.repository.ProductRepository;
import com.lacm.foodexpress_api.repository.CategoryRepository;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    public ProductController(ProductRepository productRepo, CategoryRepository categoryRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
    }

    @GetMapping
    public List<Product> all() { return productRepo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Product> one(@PathVariable Long id) {
        return productRepo.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product body) {
        // Si viene category.id en el body, buscarla
        if (body.getCategory() != null && body.getCategory().getId() != null) {
            Optional<Category> cat = categoryRepo.findById(body.getCategory().getId());
            cat.ifPresent(body::setCategory);
        }
        if (body.getPrice() == null) body.setPrice(BigDecimal.ZERO);
        Product saved = productRepo.save(body);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product body) {
        return productRepo.findById(id).map(existing -> {
            existing.setName(body.getName());
            existing.setPrice(body.getPrice());
            existing.setStock(body.getStock());
            if (body.getCategory() != null && body.getCategory().getId() != null) {
                categoryRepo.findById(body.getCategory().getId()).ifPresent(existing::setCategory);
            }
            return ResponseEntity.ok(productRepo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!productRepo.existsById(id)) return ResponseEntity.notFound().build();
        productRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
