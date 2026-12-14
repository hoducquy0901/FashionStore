package com.fashionstore.repository;

import com.fashionstore.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.math.BigDecimal;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findTop8ByStatusOrderByCreatedAtDesc(String status);
    List<Product> findByCategoryIdAndStatus(Integer categoryId, String status);
    List<Product> findByStatus(String status);

    boolean existsByCategoryId(Integer categoryId);

    @Query("select p from Product p where p.status = 'ACTIVE' "
            + "and (:name is null or lower(p.productName) like lower(concat('%', :name, '%'))) "
            + "and (:brand is null or lower(coalesce(p.brand, '')) like lower(concat('%', :brand, '%'))) "
            + "and (:categoryId is null or p.categoryId = :categoryId) "
            + "and (:minPrice is null or p.basePrice >= :minPrice) "
            + "and (:maxPrice is null or p.basePrice <= :maxPrice) "
            + "order by p.createdAt desc, p.productId desc")
    List<Product> searchActive(@Param("name") String name, @Param("brand") String brand,
                               @Param("categoryId") Integer categoryId,
                               @Param("minPrice") BigDecimal minPrice,
                               @Param("maxPrice") BigDecimal maxPrice);

    @Query("select p from Product p where (:status = '' or p.status = :status) "
            + "and (:keyword = '' or lower(p.productName) like lower(concat('%', :keyword, '%')) "
            + "or lower(coalesce(p.brand, '')) like lower(concat('%', :keyword, '%'))) "
            + "order by p.createdAt desc, p.productId desc")
    Page<Product> searchAdmin(@Param("status") String status, @Param("keyword") String keyword,
                              Pageable pageable);
}
