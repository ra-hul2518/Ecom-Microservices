package com.app.ecom.service;

import com.app.ecom.dto.CartItemRequest;
import com.app.ecom.model.CartItem;
import com.app.ecom.model.Product;
import com.app.ecom.model.User;
import com.app.ecom.repository.CartItemRepository;
import com.app.ecom.repository.ProductRepository;
import com.app.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    public boolean addToCart(String userId, CartItemRequest request) {
        Optional<Product> productOpt=productRepository.findById(request.getProductId());
        if(productOpt.isEmpty())return false;

        Product product=productOpt.get();
        if(product.getStockQuantity()<request.getQuantity())
            return false;

        Optional<User>userOpt=userRepository.findById(Long.valueOf(userId));
        if(userOpt.isEmpty())return false;
        User user=userOpt.get();

        CartItem existingCartItem=cartItemRepository.findByUserAndProduct(user,product);
        if(existingCartItem!=null){
            existingCartItem.setQuantity(existingCartItem.getQuantity()+request.getQuantity());
            existingCartItem.setPrice(product.getPrice());
            cartItemRepository.save(existingCartItem);
        }
        else{
            CartItem cartItem=new CartItem();
            cartItem.setQuantity(request.getQuantity());
            cartItem.setProduct(product);
            cartItem.setUser(user);
            cartItem.setPrice(product.getPrice());
            cartItemRepository.save(cartItem);


        }
        return true;



    }

    public boolean deleteItemFromCart(String userId, Long productId) {
        Optional<Product> productOpt=productRepository.findById(productId);
        if(productOpt.isEmpty())return false;

        Optional<User>userOpt=userRepository.findById(Long.valueOf(userId));
        if(userOpt.isEmpty())return false;
        User user=userOpt.get();
        Product product=productOpt.get();

        CartItem cartItem = cartItemRepository.findByUserAndProduct(user, product);

        if (cartItem == null) {
            return false;
        }

        cartItemRepository.delete(cartItem);

        return true;



    }

    public List<CartItem> getCartForUser(String userId) {
        User user=userRepository.findById(Long.valueOf(userId)).orElseThrow(()->new RuntimeException("User not found"));

    return cartItemRepository.findByUser(user);



    }

    public void clearCart(String userId) {

        userRepository.findById(Long.valueOf(userId)).ifPresent(user->
                cartItemRepository.deleteByUser(user));
    }
}
