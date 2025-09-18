package com.lacm.foodexpress_api.repository;

	import org.springframework.data.jpa.repository.JpaRepository;
	import com.lacm.foodexpress_api.entity.Category;

	public interface CategoryRepository extends JpaRepository<Category, Long> { }



