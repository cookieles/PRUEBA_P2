package com.lacm.foodexpress_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.lacm.foodexpress_api.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> { }