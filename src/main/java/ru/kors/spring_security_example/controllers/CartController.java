package ru.kors.spring_security_example.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.kors.spring_security_example.config.MyUserDetails;
import ru.kors.spring_security_example.models.Cart;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.services.CartService;
import ru.kors.spring_security_example.services.CarService;
import ru.kors.spring_security_example.services.OrderService;

import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;

@Controller
@RequestMapping("/cart")
public class CartController {
    
    private static final Logger logger = Logger.getLogger(CartController.class.getName());
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private CarService carService;
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping
    public String getCart(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            
            List<Cart> cartItems = cartService.getCartByUser(user.getId());
            model.addAttribute("cartItems", cartItems);
            model.addAttribute("user", user);
            model.addAttribute("userRole", user.getRole().name());
            

            BigDecimal totalAmount = cartItems.stream()
                .map(item -> item.getCar().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            model.addAttribute("totalAmount", totalAmount);
        }
        return "cart/list";
    }
    
    @GetMapping("/add/{carId}")
    public String addToCart(@PathVariable Long carId, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            if (authentication != null && authentication.isAuthenticated()) {
                MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
                User user = userDetails.getUser();
                
                logger.info("Adding car " + carId + " to cart for user " + user.getUsername());
                
                carService.getCarById(carId).ifPresent(car -> {
                    cartService.addToCart(user, car);
                    logger.info("Car " + carId + " added to cart for user " + user.getUsername());
                    redirectAttributes.addFlashAttribute("message", "Автомобиль добавлен в корзину!");
                });
            } else {
                logger.warning("Unauthenticated user tried to add car to cart");
                redirectAttributes.addFlashAttribute("error", "Необходимо войти в систему");
            }
        } catch (Exception e) {
            logger.severe("Error adding car to cart: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Ошибка при добавлении в корзину: " + e.getMessage());
        }
        return "redirect:/cars";
    }
    
    @GetMapping("/remove/{carId}")
    public String removeFromCart(@PathVariable Long carId, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            
            cartService.removeFromCart(user.getId(), carId);
        }
        return "redirect:/cart";
    }
    
    @GetMapping("/clear")
    public String clearCart(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            
            cartService.clearCart(user.getId());
        }
        return "redirect:/cart";
    }

    @GetMapping("/increment/{carId}")
    public String incrementQuantity(@PathVariable Long carId, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            if (authentication != null && authentication.isAuthenticated()) {
                MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
                User user = userDetails.getUser();
                
                cartService.incrementQuantity(user.getId(), carId);
                redirectAttributes.addFlashAttribute("message", "Количество увеличено!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при изменении количества: " + e.getMessage());
        }
        return "redirect:/cart";
    }

    @GetMapping("/decrement/{carId}")
    public String decrementQuantity(@PathVariable Long carId, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            if (authentication != null && authentication.isAuthenticated()) {
                MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
                User user = userDetails.getUser();
                
                cartService.decrementQuantity(user.getId(), carId);
                redirectAttributes.addFlashAttribute("message", "Количество уменьшено!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при изменении количества: " + e.getMessage());
        }
        return "redirect:/cart";
    }
    
    @PostMapping("/checkout")
    public String checkout(Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            if (authentication != null && authentication.isAuthenticated()) {
                MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
                User user = userDetails.getUser();

                List<Cart> cartItems = cartService.getCartByUser(user.getId());
                
                if (cartItems == null || cartItems.isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "Корзина пуста");
                    return "redirect:/cart";
                }

                orderService.createOrderFromCart(user, cartItems);

                cartService.clearCart(user.getId());
                
                redirectAttributes.addFlashAttribute("message", "Спасибо за покупку! Ваш заказ оформлен.");
                logger.info("Order created for user " + user.getId() + " with " + cartItems.size() + " items");
            } else {
                redirectAttributes.addFlashAttribute("error", "Необходимо войти в систему");
            }
        } catch (Exception e) {
            logger.severe("Error during checkout: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Ошибка при оформлении заказа: " + e.getMessage());
        }
        return "redirect:/cart";
    }
}
