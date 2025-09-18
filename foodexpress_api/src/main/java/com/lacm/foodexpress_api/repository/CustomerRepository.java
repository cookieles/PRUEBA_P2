package com.lacm.foodexpress_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.lacm.foodexpress_api.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> { }
