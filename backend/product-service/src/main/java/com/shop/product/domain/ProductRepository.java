package com.shop.product.domain;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    /** Paramètres vides plutôt que null : évite l'erreur de typage des paramètres null sous PostgreSQL. */
    @Query("""
           select p from Product p
           where (:q = '' or lower(p.name) like lower(concat('%', :q, '%'))
                          or lower(p.description) like lower(concat('%', :q, '%')))
             and (:category = '' or p.category = :category)
           """)
    List<Product> searchRaw(@Param("q") String q, @Param("category") String category, Pageable pageable);

    default List<Product> search(String q, String category, Pageable pageable) {
        return searchRaw(q == null ? "" : q.trim(), category == null ? "" : category.trim(), pageable);
    }
}
