package com.example.lance;

import java.util.List;

public interface IOrderDAO {
    boolean create(Order order);
    List<Order> findAll();
    List<Order> findByUserId(int userId);
    boolean updateStatus(int orderId, String status);
    boolean delete(int id);
}
