package com.example.fooddelivery.service;

import com.example.fooddelivery.model.Order;
import com.example.fooddelivery.model.Driver;
import com.example.fooddelivery.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final DriverService driverService;

    public OrderService(OrderRepository orderRepository, DriverService driverService) {
        this.orderRepository = orderRepository;
        this.driverService = driverService;
    }

    // Lấy danh sách đơn chờ giao (PENDING - chưa có tài xế)
    public List<Order> getPendingOrders() {
        return orderRepository.findByStatus(0); // 0 = PENDING
    }

    // Lấy đơn hàng theo ID
    public Order getOrderById(String orderId) {
        return orderRepository.findById(orderId).orElse(null);
    }

    // Tài xế nhận đơn
    public Order assignOrder(String orderId, String driverId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            
            // Kiểm tra đơn có phải đang PENDING không
            if (order.getStatus() != 0) { // 0 = PENDING
                return null; // Đơn đã được nhận bởi tài xế khác
            }
            
            // Lấy thông tin tài xế
            Driver driver = driverService.getDriverById(driverId);
            if (driver == null) {
                return null;
            }
            
            // Gán đơn cho tài xế
            order.setDriverId(driverId);
            order.setDriverName(driver.getName());
            order.setStatus(1); // 1 = ASSIGNED
            order.setAssignedAt(LocalDateTime.now());
            
            return orderRepository.save(order);
        }
        return null;
    }

    // Cập nhật trạng thái giao hàng
    public Order updateOrderStatus(String orderId, Integer status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            
            // Nếu hoàn thành, cập nhật thời gian
            if (status == 4) { // 4 = COMPLETED
                order.setCompletedAt(LocalDateTime.now());
                
                // Tăng số đơn đã hoàn thành của tài xế
                if (order.getDriverId() != null) {
                    driverService.incrementCompletedOrders(order.getDriverId());
                }
            }
            
            return orderRepository.save(order);
        }
        return null;
    }

    // Lấy đơn hàng của tài xế
    public List<Order> getOrdersByDriver(String driverId) {
        return orderRepository.findByDriverId(driverId);
    }

    // Tạo đơn hàng mới (để test)
    public Order createOrder(Order order) {
        if (order.getStatus() == null) {
            order.setStatus(0); // 0 = PENDING
        }
        if (order.getCreatedAt() == null) {
            order.setCreatedAt(LocalDateTime.now());
        }
        // Đảm bảo có địa chỉ lấy hàng mặc định
        if (order.getPickupAddress() == null || order.getPickupAddress().isEmpty()) {
            order.setPickupAddress("70 Tô Ký, Tân Chánh Hiệp, Quận 12, Hồ Chí Minh");
        }
        // Đảm bảo có tên cửa hàng mặc định
        if (order.getRestaurantName() == null || order.getRestaurantName().isEmpty()) {
            order.setRestaurantName("sakedo");
        }
        return orderRepository.save(order);
    }

    // Lấy tất cả đơn hàng
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ===== CHỨC NĂNG MỚI =====
    
    // Tài xế từ chối đơn
    public Order rejectOrder(String orderId, String driverId, String reason, String notes) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            
            // Kiểm tra đơn có phải PENDING không
            if (order.getStatus() != 0) {
                return null; // Chỉ từ chối được đơn PENDING
            }
            
            // Thêm driver vào danh sách đã từ chối
            List<String> rejectedBy = order.getRejectedBy();
            if (rejectedBy == null) {
                rejectedBy = new java.util.ArrayList<>();
            }
            
            // Kiểm tra driver đã từ chối chưa
            if (rejectedBy.contains(driverId)) {
                return null; // Đã từ chối rồi
            }
            
            rejectedBy.add(driverId);
            order.setRejectedBy(rejectedBy);
            order.setRejectedReason(reason);
            order.setRejectedNotes(notes);
            order.setRejectedAt(LocalDateTime.now());
            
            return orderRepository.save(order);
        }
        return null;
    }

    // Đánh dấu đơn giao thất bại
    public Order markOrderAsFailed(String orderId, String reason, String notes) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(5); // 5 = FAILED
            
            // Thêm lý do thất bại vào note
            String currentNote = order.getNote() != null ? order.getNote() : "";
            if (notes != null && !notes.isEmpty()) {
                order.setNote(currentNote + " | Failed: " + reason + " - " + notes);
            } else {
                order.setNote(currentNote + " | Failed: " + reason);
            }
            
            order.setCompletedAt(LocalDateTime.now());
            
            // Tăng số đơn thất bại của tài xế
            if (order.getDriverId() != null) {
                driverService.incrementFailedOrders(order.getDriverId());
            }
            
            return orderRepository.save(order);
        }
        return null;
    }

    // Cập nhật trạng thái với logic hoàn thiện hơn
    public Order updateOrderStatusWithEarnings(String orderId, Integer status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            
            // Nếu hoàn thành, cập nhật thời gian và thu nhập
            if (status == 4) { // 4 = COMPLETED
                order.setCompletedAt(java.time.LocalDateTime.now());
                
                System.out.println("=== ORDER COMPLETION ===");
                System.out.println("Order ID: " + orderId);
                System.out.println("Driver ID: " + order.getDriverId());
                System.out.println("Shipping Fee: " + order.getShippingFee());
                
                // Tăng số đơn đã hoàn thành của tài xế
                if (order.getDriverId() != null) {
                    driverService.incrementCompletedOrders(order.getDriverId());
                    System.out.println("Incremented completed orders");
                    
                    // Cập nhật thu nhập - luôn cập nhật, không cần kiểm tra null
                    Double shippingFee = order.getShippingFee() != null ? order.getShippingFee() : 0.0;
                    System.out.println("Calling updateEarnings with shippingFee: " + shippingFee);
                    driverService.updateEarnings(order.getDriverId(), shippingFee);
                    System.out.println("Updated earnings");
                } else {
                    System.out.println("WARNING: Driver ID is null!");
                }
            }
            
            return orderRepository.save(order);
        }
        return null;
    }

    // Expose OrderRepository for DriverService (temporary solution)
    public OrderRepository getOrderRepository() {
        return this.orderRepository;
    }

    // Lấy đơn theo driver và status
    public List<Order> getOrdersByDriverAndStatus(String driverId, Integer status) {
        List<Order> allOrders = orderRepository.findByDriverId(driverId);
        if (status != null) {
            allOrders.removeIf(order -> !status.equals(order.getStatus()));
        }
        return allOrders;
    }

    // Cập nhật địa chỉ lấy hàng mặc định cho tất cả đơn hàng
    public int updateAllOrdersPickupAddress() {
        List<Order> allOrders = orderRepository.findAll();
        int updatedCount = 0;
        
        for (Order order : allOrders) {
            boolean needUpdate = false;
            
            if (order.getPickupAddress() == null || order.getPickupAddress().isEmpty()) {
                order.setPickupAddress("70 Tô Ký, Tân Chánh Hiệp, Quận 12, Hồ Chí Minh");
                needUpdate = true;
            }
            
            if (order.getRestaurantName() == null || order.getRestaurantName().isEmpty()) {
                order.setRestaurantName("sakedo");
                needUpdate = true;
            }
            
            if (needUpdate) {
                orderRepository.save(order);
                updatedCount++;
            }
        }
        
        return updatedCount;
    }
}

