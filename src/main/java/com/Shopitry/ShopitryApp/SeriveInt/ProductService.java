package com.Shopitry.ShopitryApp.SeriveInt;

import java.util.List;

import com.Shopitry.ShopitryApp.dto.ProductRequest;
import com.Shopitry.ShopitryApp.entity.Product;

public interface ProductService {
    Product createProduct(ProductRequest request);
    Product updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);
    Product getProductById(Long id);
    List<Product> getAllProducts();
    List<Product> getProductsByCategory(Product.Category category);
    List<Product> searchProducts(String keyword);
    List<Product> getAvailableProducts();
}
