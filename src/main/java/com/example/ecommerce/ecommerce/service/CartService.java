package com.example.ecommerce.ecommerce.service;

import com.example.ecommerce.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.ecommerce.dto.CartItemResponse;
import com.example.ecommerce.ecommerce.model.CartItem;
import com.example.ecommerce.ecommerce.model.Product;
import com.example.ecommerce.ecommerce.repository.CartItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private ProductService productService;
    
    public CartItem addToCart(AddToCartRequest request) {
        // Validate product exists
        Product product = productService.getProductById(request.getProductId());
        
        // Check if product has sufficient stock
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock for product: " + product.getName());
        }
        
        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartItemRepository
                .findByUserIdAndProductId(request.getUserId(), request.getProductId());
        
        if (existingItem.isPresent()) {
            // Update quantity
            CartItem cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
            return cartItemRepository.save(cartItem);
        } else {
            // Add new item to cart
            CartItem cartItem = new CartItem();
            cartItem.setUserId(request.getUserId());
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            return cartItemRepository.save(cartItem);
        }
    }
    
    public List<CartItemResponse> getUserCart(String userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        List<CartItemResponse> response = new ArrayList<>();
        
        for (CartItem item : cartItems) {
            Product product = productService.getProductById(item.getProductId());
            CartItemResponse cartItemResponse = new CartItemResponse();
            cartItemResponse.setId(item.getId());
            cartItemResponse.setProductId(item.getProductId());
            cartItemResponse.setQuantity(item.getQuantity());
            cartItemResponse.setProduct(product);
            response.add(cartItemResponse);
        }
        
        return response;
    }
    
    @Transactional
    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }
    
    public List<CartItem> getCartItems(String userId) {
        return cartItemRepository.findByUserId(userId);
    }
}
