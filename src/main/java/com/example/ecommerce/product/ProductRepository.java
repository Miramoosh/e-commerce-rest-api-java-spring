package com.example.ecommerce.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
	@Query("select p from ProductEntity p where p.active = true and (:query is null or "
			+ "lower(p.name) like lower(concat('%', :query, '%')) or "
			+ "lower(p.sku) like lower(concat('%', :query, '%'))) ")
	Page<ProductEntity> searchActive(@Param("query") String query, Pageable pageable);
}
