package com.project.code.Service;


import com.project.code.Model.*;
import com.project.code.Repo.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private StoreRepository storeRepository;
    @Autowired
    private OrderDetailsRepository orderDetailsRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;


    public OrderService(ProductRepository productRepository, InventoryRepository inventoryRepository, CustomerRepository customerRepository,StoreRepository storeRepository,OrderDetailsRepository orderDetailsRepository, OrderItemRepository orderItemRepository){

        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.customerRepository =customerRepository;
        this.storeRepository = storeRepository;
        this.orderDetailsRepository = orderDetailsRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public void saveOrder(PlaceOrderRequestDTO placeOrderRequestDTO){

        Customer customer = customerRepository.findByEmail(placeOrderRequestDTO.getCustomerEmail());

        if(customer == null){
            customer = new Customer();

            customer.setEmail(placeOrderRequestDTO.getCustomerEmail());
            customer.setName(placeOrderRequestDTO.getCustomerName());
            customer.setPhone(placeOrderRequestDTO.getCustomerPhone());
            customerRepository.save(customer);
        }

        Store store = storeRepository.findById(placeOrderRequestDTO.getStoreId()).
                orElseThrow(()-> new RuntimeException("Store not found"));

        OrderDetails order = new OrderDetails();
        order.setCustomer(customer);
        order.setStore(store);
        order.setTotalPrice(placeOrderRequestDTO.getTotalPrice());
        order.setDate(LocalDateTime.now());

        orderDetailsRepository.save(order);

        for(PurchaseProductDTO item : placeOrderRequestDTO.getPurchaseProduct()){
            Optional<Inventory> inventoryOpt = inventoryRepository.findByProductIdAndStoreId(item.getId(), placeOrderRequestDTO.getStoreId());

            if(inventoryOpt.isEmpty()){
                throw new RuntimeException("Inventory not found");
            }
            Inventory inventory = inventoryOpt.get();

            if(inventory.getStockLevel()< item.getQuantity()){
                throw new RuntimeException("Not enough stock");

            }

            inventory.setStockLevel(inventory.getStockLevel() - item.getQuantity());

            inventoryRepository.save(inventory);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderDetails(order);
            orderItem.setId(item.getId());
            orderItem.setQuantity(item.getQuantity());
            orderItemRepository.save(orderItem);

        }



    }


   
}
