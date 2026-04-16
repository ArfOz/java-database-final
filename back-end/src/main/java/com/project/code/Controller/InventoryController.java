package com.project.code.Controller;

import com.project.code.Model.CombinedRequest;
import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;
import jakarta.validation.constraints.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private ServiceClass serviceClass;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;


    @PutMapping("/update")
    public Map<String, String> updateInventory(@RequestBody CombinedRequest combinedRequest) {

        Map<String, String> response = new HashMap<>();

        try {
            boolean isValid = serviceClass.validateProductId(combinedRequest.getProduct().getId());

            if (!isValid) {
                response.put("message", "Np product");

                return response;
            }

            Optional<Inventory> isInventory = inventoryRepository.findById(combinedRequest.getInventory().getId());

            if (isInventory.isEmpty()) {
                response.put("message", "No data");
                return response;
            }


            inventoryRepository.save(combinedRequest.getInventory());

            productRepository.save(combinedRequest.getProduct());

            response.put("message", "Successfully updated product");


        } catch (Exception e) {
            response.put("message", "Enexpected error");

        }

        return response;


    }

    @PostMapping("/inventory")
    public Map<String, String> saveInventory(@RequestBody Inventory inventory) {
        Map<String, String> response = new HashMap<>();

        Boolean existInventory = serviceClass.validateInventory(inventory);
        if (existInventory) {
            response.put("message", "inventory already exists");
        }

        inventoryRepository.save(inventory);

        response.put("message", "Data saved successfully");
        return response;
    }

    @GetMapping("/products")
    public Map<String, Object> getAllProducts(long storeId) {

        Map<String, Object> response = new HashMap<>();

        List<Product> products = productRepository.findProductsByStoreId(storeId);

        response.put("Products", products);

        return response;
    }

    @GetMapping("filter/{category}/{name}/{storeId}")
    public Map<String, Object> getProductName(@PathVariable String category, @PathVariable String name, @PathVariable long storeId

    ) {
        Map<String, Object> response = new HashMap<>();

        List<Product> products;

        try {


            if (category.equals("null")) {
                products = productRepository.findByNameLike(storeId, name);


            } else if (name.equals("null")) {
                products = productRepository.findByCategoryAndStoreId(storeId, category);


            } else {
                products = productRepository.findByNameAndCategory(storeId, name, category);

            }

            response.put("Products", products);
            return response;


        } catch (Exception e) {
            response.put("error", "An error occurred: " + e.getMessage());

        }

        return response;

    }


    @GetMapping("search/{name}/{storeId}")
    public Map<String, Object> searchProduct(@PathVariable String category, @PathVariable String name, @PathVariable Long storeId) {

        Map<String, Object> response = new HashMap<>();

        List<Product> products;
        try {


            products = productRepository.findByNameLike(storeId, name);
            response.put("message", products);
            return response;


        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    @DeleteMapping("/{id}")
    public Map<String, String> removeProduct(@PathVariable Long id) {

        Map<String, String> response = new HashMap<>();
        Product product;

        try {
            Boolean isExist = serviceClass.validateProductId(id);

            if (!isExist) {
                response.put("message", "Product doesn't exist");
            }
            inventoryRepository.deleteByProductId(id);

            response.put("message", "Deleted Successfully");

            return response;
        } catch (Exception e) {
            throw new RuntimeException("Error occurred");
        }

    }

    @GetMapping("validate/{quantity}/{storeId}/{productId}")
    public Boolean validateQuantity(@PathVariable Integer quantity, @PathVariable Long storeId, @PathVariable Long productId) {
        Boolean response;
        try {
            Optional<Inventory> inventory = inventoryRepository.findByProductIdAndStoreId(productId, storeId);

            if( inventory.isPresent()){
                int stock = inventory.get().getStockLevel();
                if (stock >= quantity) {
                    return true;
                } else {
                    return false;
                }
            }
            else{
                return false;
            }


        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }


}
