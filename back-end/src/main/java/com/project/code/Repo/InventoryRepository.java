package com.project.code.Repo;


import com.project.code.Model.Inventory;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long > {



    Optional<Inventory> findByProductIdAndStoreId(Long productId, Long storeId);

    List<Inventory> findByStore_Id(Long store_id);


    @Modifying
    @Transactional
    @Query("DELETE FROM Inventory i where i.product.id =:productId")
    void deleteByProductId(@Param("productId") Long productId);



}
