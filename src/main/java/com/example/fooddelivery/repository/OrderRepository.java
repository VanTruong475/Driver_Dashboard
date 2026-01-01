package com.example.fooddelivery.repository;

import com.example.fooddelivery.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OrderRepository extends MongoRepository<Order, String> {
    
    // Tìm đơn hàng theo trạng thái
    List<Order> findByStatus(Integer status);
    
    // Tìm đơn hàng theo tài xế
    List<Order> findByDriverId(String driverId);
}
