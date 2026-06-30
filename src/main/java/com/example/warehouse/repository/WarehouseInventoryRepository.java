package com.example.warehouse.repository;

import com.example.warehouse.model.WarehouseInventory;
import com.example.warehouse.model.WarehouseStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WarehouseInventoryRepository extends JpaRepository<WarehouseInventory, Long> {
    Optional<WarehouseInventory> findByWarehouseIdAndProductId(Long warehouseId, Long productId);

    @Query("""
            select wi from WarehouseInventory wi
            join fetch wi.warehouse w
            join fetch wi.product p
            where p.id = :productId
              and w.status = :status
              and wi.availableQuantity >= :quantity
            order by wi.availableQuantity desc
            """)
    List<WarehouseInventory> findCandidateInventories(
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity,
            @Param("status") WarehouseStatus status
    );

    @Query("""
            select coalesce(sum(wi.availableQuantity), 0)
            from WarehouseInventory wi
            where wi.warehouse.id = :warehouseId
            """)
    Integer sumAvailableQuantityByWarehouseId(@Param("warehouseId") Long warehouseId);
}
