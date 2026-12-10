package com.ecommerce.pcstore.repository;

import com.ecommerce.pcstore.model.ComponentType;
import com.ecommerce.pcstore.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    List<Product> findByCategoryIdAndActiveTrue(Long categoryId);

    @Query("select p from Product p where p.active = true and " +
           "(lower(p.name) like lower(concat('%', :term, '%')) or " +
           " lower(p.brand) like lower(concat('%', :term, '%')) or " +
           " lower(p.description) like lower(concat('%', :term, '%')))")
    List<Product> search(@Param("term") String term);

    List<Product> findByComponentTypeAndSocketAndActiveTrue(ComponentType componentType, String socket);
}
