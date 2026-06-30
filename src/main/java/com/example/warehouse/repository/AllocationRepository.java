package com.example.warehouse.repository;

import com.example.warehouse.model.Allocation;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AllocationRepository extends JpaRepository<Allocation, Long>, JpaSpecificationExecutor<Allocation> {
    @Query(
            value = """
            select a from Allocation a
            join fetch a.product p
            join fetch a.warehouse w
            where (:productId is null or p.id = :productId)
              and (:warehouseId is null or w.id = :warehouseId)
              and (:fromDate is null or a.allocatedAt >= :fromDate)
              and (:toDate is null or a.allocatedAt <= :toDate)
            """,
            countQuery = """
            select count(a) from Allocation a
            join a.product p
            join a.warehouse w
            where (:productId is null or p.id = :productId)
              and (:warehouseId is null or w.id = :warehouseId)
              and (:fromDate is null or a.allocatedAt >= :fromDate)
              and (:toDate is null or a.allocatedAt <= :toDate)
            """
    )
    Page<Allocation> search(
            @Param("productId") Long productId,
            @Param("warehouseId") Long warehouseId,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );
}
