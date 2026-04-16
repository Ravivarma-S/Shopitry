package com.Shopitry.ShopitryApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;


import com.Shopitry.ShopitryApp.entity.Cart;
import com.Shopitry.ShopitryApp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);
    Optional<Cart> findByUserId(Long userId);
}