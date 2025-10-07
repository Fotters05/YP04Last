package ru.kors.spring_security_example.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kors.spring_security_example.models.Cart;
import ru.kors.spring_security_example.models.Car;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.repository.CartRepository;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
@Transactional
public class CartService {
    
    private static final Logger logger = Logger.getLogger(CartService.class.getName());
    
    @Autowired
    private CartRepository cartRepository;
    
    public List<Cart> getCartByUser(Long userId) {
        return cartRepository.findByUserId(userId);
    }
    
    public void addToCart(User user, Car car) {
        try {
            logger.info("Adding car " + car.getId() + " to cart for user " + user.getId());
            Optional<Cart> existingCart = cartRepository.findByUserIdAndCarId(user.getId(), car.getId());
            if (existingCart.isEmpty()) {
                Cart cart = new Cart();
                cart.setUser(user);
                cart.setCar(car);
                cart.setQuantity(1);
                cartRepository.save(cart);
                logger.info("Car " + car.getId() + " successfully added to cart for user " + user.getId());
            } else {
                Cart existingCartItem = existingCart.get();
                if (existingCartItem.getQuantity() < 5) {
                    existingCartItem.setQuantity(existingCartItem.getQuantity() + 1);
                    cartRepository.save(existingCartItem);
                    logger.info("Increased quantity for car " + car.getId() + " to " + existingCartItem.getQuantity() + " for user " + user.getId());
                } else {
                    logger.info("Car " + car.getId() + " already at maximum quantity (5) for user " + user.getId());
                }
            }
        } catch (Exception e) {
            logger.severe("Error adding car to cart: " + e.getMessage());
            throw e;
        }
    }
    
    public void removeFromCart(Long userId, Long carId) {
        cartRepository.deleteByUserIdAndCarId(userId, carId);
    }
    
    public void clearCart(Long userId) {
        List<Cart> cartItems = cartRepository.findByUserId(userId);
        cartRepository.deleteAll(cartItems);
    }
    
    public Long getCartCount(Long userId) {
        return cartRepository.countByUserId(userId);
    }
    
    public boolean isInCart(Long userId, Long carId) {
        return cartRepository.findByUserIdAndCarId(userId, carId).isPresent();
    }
    
    public void updateQuantity(Long userId, Long carId, Integer quantity) {
        if (quantity < 1 || quantity > 5) {
            throw new IllegalArgumentException("Количество должно быть от 1 до 5");
        }
        
        Optional<Cart> cartItem = cartRepository.findByUserIdAndCarId(userId, carId);
        if (cartItem.isPresent()) {
            Cart cart = cartItem.get();
            cart.setQuantity(quantity);
            cartRepository.save(cart);
            logger.info("Updated quantity for car " + carId + " to " + quantity + " for user " + userId);
        }
    }
    
    public void incrementQuantity(Long userId, Long carId) {
        Optional<Cart> cartItem = cartRepository.findByUserIdAndCarId(userId, carId);
        if (cartItem.isPresent()) {
            Cart cart = cartItem.get();
            if (cart.getQuantity() < 5) {
                cart.setQuantity(cart.getQuantity() + 1);
                cartRepository.save(cart);
                logger.info("Incremented quantity for car " + carId + " to " + cart.getQuantity() + " for user " + userId);
            }
        }
    }
    
    public void decrementQuantity(Long userId, Long carId) {
        Optional<Cart> cartItem = cartRepository.findByUserIdAndCarId(userId, carId);
        if (cartItem.isPresent()) {
            Cart cart = cartItem.get();
            if (cart.getQuantity() > 1) {
                cart.setQuantity(cart.getQuantity() - 1);
                cartRepository.save(cart);
                logger.info("Decremented quantity for car " + carId + " to " + cart.getQuantity() + " for user " + userId);
            } else {
                removeFromCart(userId, carId);
                logger.info("Removed car " + carId + " from cart for user " + userId + " (quantity was 1)");
            }
        }
    }
}
