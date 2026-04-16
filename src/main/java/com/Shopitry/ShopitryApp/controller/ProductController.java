package com.Shopitry.ShopitryApp.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.Shopitry.ShopitryApp.SeriveInt.ProductService;
import com.Shopitry.ShopitryApp.dto.ApiResponse;
import com.Shopitry.ShopitryApp.dto.ProductRequest;
import com.Shopitry.ShopitryApp.entity.Product;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController 
{

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

   

    @GetMapping
    public ResponseEntity<ApiResponse<List<Product>>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return new ResponseEntity<>(
                ApiResponse.success(products),
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return new ResponseEntity<>(
                ApiResponse.success(product),
                HttpStatus.OK
        );
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Product>>> getAvailableProducts() {
        List<Product> products = productService.getAvailableProducts();
        return new ResponseEntity<>(
                ApiResponse.success(products),
                HttpStatus.OK
        );
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByCategory(
            @PathVariable Product.Category category) {
        List<Product> products = productService.getProductsByCategory(category);
        return new ResponseEntity<>(
                ApiResponse.success(products),
                HttpStatus.OK
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Product>>> searchProducts(@RequestParam String keyword) {
        List<Product> products = productService.searchProducts(keyword);
        return new ResponseEntity<>(
                ApiResponse.success(products),
                HttpStatus.OK
        );
    }

    //Admin-only endpoints

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Product>> createProduct(@RequestBody ProductRequest request) {
        Product product = productService.createProduct(request);
        return new ResponseEntity<>(
                ApiResponse.success("Product created successfully", product),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest request) {
        Product product = productService.updateProduct(id, request);
        return new ResponseEntity<>(
                ApiResponse.success("Product updated successfully", product),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return new ResponseEntity<>(
                ApiResponse.success("Product deleted successfully", "Deleted product id: " + id),
                HttpStatus.OK
        );
    }
}
