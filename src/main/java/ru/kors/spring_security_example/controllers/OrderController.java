package ru.kors.spring_security_example.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kors.spring_security_example.config.MyUserDetails;
import ru.kors.spring_security_example.models.Order;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.services.OrderService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping
    public String getAllOrders(Model model, Authentication authentication) {
        try {
            // Простая проверка аутентификации
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }
            
            // Получаем пользователя
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            
            // Загружаем заказы с безопасной обработкой
            List<Order> orders = new ArrayList<>();
            try {
                if (user.getRole() == User.UserRole.CUSTOMER) {
                    orders = orderService.getOrdersByUser(user.getId());
                } else {
                    orders = orderService.getAllOrders();
                }
                System.err.println("Loaded " + orders.size() + " orders for user: " + user.getUsername());
            } catch (Exception e) {
                System.err.println("Error loading orders: " + e.getMessage());
                e.printStackTrace();
                // Если ошибка, показываем пустой список
                orders = new ArrayList<>();
            }

            model.addAttribute("orders", orders);
            model.addAttribute("user", user);
            model.addAttribute("userRole", user.getRole().name());
            
            return "orders/list";
        } catch (Exception e) {
            System.err.println("Error in getAllOrders: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/login";
        }
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER', 'ADMIN')")
    public String getOrderById(@PathVariable Long id, Model model, Authentication authentication) {
        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();
        
        Order order = orderService.getOrderById(id).orElse(null);
        if (order != null && (user.getRole() != User.UserRole.CUSTOMER || order.getUser().getId().equals(user.getId()))) {
            model.addAttribute("order", order);
            return "orders/detail";
        }
        
        return "redirect:/orders";
    }
    
    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        Order order = orderService.getOrderById(id).orElse(null);
        if (order != null) {
            try {
                Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status);
                order.setStatus(orderStatus);
                orderService.saveOrder(order);
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid status: " + status);
            }
        }
        return "redirect:/orders";
    }
}
