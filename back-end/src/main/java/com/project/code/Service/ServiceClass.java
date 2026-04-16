package com.project.code.Service;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ServiceClass {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public ServiceClass(InventoryRepository inventoryRepository, ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }


    public Boolean validateInventory(Inventory inventory) {

        Inventory existing = inventoryRepository.
                findByProductIdAndStoreId(
                        inventory.getProduct().getId(),
                        inventory.getStore().getId()
                );

        return existing == null;

    }

    public Boolean validateProduct(Product product) {

        Optional<Product> existing = productRepository.findByName(product.getName());

        return existing.isPresent();

    }

    public Boolean validateProductId(long product) {

        Optional<Product> existing = productRepository.findById(product);

        return existing.isPresent();

    }

    public Inventory getInventoryId(Inventory inventory) {

        Optional<Inventory> inventoryDetails = inventoryRepository.
                findByProductIdAndStoreId(
                        inventory.getProduct().getId(),
                        inventory.getStore().getId()
                );

        return inventory;

    }


}
