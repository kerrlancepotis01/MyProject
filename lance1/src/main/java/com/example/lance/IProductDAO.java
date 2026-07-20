package com.example.lance;

import java.util.List;

public interface IProductDAO {
    boolean create(Product product);
    List<Product> findAll();
    Product findById(int id);
    List<Product> searchByName(String keyword);
    boolean update(Product product);
    boolean delete(int id);
    boolean updateStock(int productId, int quantityChange);
}
