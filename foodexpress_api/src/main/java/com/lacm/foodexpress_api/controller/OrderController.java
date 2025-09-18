package com.lacm.foodexpress_api.controller;


import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.math.BigDecimal;

import com.lacm.foodexpress_api.entity.*;
import com.lacm.foodexpress_api.repository.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;

    public OrderController(OrderRepository orderRepo, CustomerRepository customerRepo, ProductRepository productRepo) {
        this.orderRepo = orderRepo;
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
    }

    @GetMapping
    public List<Order> all() {
        return orderRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> one(@PathVariable Long id) {
        return orderRepo.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Order> create(@RequestBody Order order) {
        // verificar cliente
        if (order.getCustomer() != null && order.getCustomer().getId() != null) {
            customerRepo.findById(order.getCustomer().getId())
                        .ifPresent(order::setCustomer);
        }

        // calcular total y enlazar items
        BigDecimal total = BigDecimal.ZERO;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                if (item.getProduct() != null && item.getProduct().getId() != null) {
                    Product p = productRepo.findById(item.getProduct().getId())
                                           .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
                    item.setProduct(p);
                    item.setUnitPrice(p.getPrice());
                    item.setOrder(order);

                    total = total.add(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));

                    // descontar stock
                    p.setStock(p.getStock() - item.getQuantity());
                    productRepo.save(p);
                }
            }
        }
        order.setTotal(total);

        Order saved = orderRepo.save(order);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody Order body) {
        return orderRepo.findById(id).map(existing -> {
            existing.setStatus(body.getStatus());
            return ResponseEntity.ok(orderRepo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!orderRepo.existsById(id)) return ResponseEntity.notFound().build();
        orderRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

