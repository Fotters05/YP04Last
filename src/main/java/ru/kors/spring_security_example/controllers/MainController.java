package ru.kors.spring_security_example.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.kors.spring_security_example.config.MyUserDetails;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.services.CarService;
import ru.kors.spring_security_example.services.CartService;
import ru.kors.spring_security_example.services.FavoriteService;

@Controller
public class MainController {
    
    @Autowired
    private CarService carService;
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private FavoriteService favoriteService;
    
    @GetMapping("/")
    public String home(Model model, Authentication authentication) {
        model.addAttribute("cars", carService.getAllCars());
        
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            model.addAttribute("user", user);
            model.addAttribute("userRole", user.getRole().name());
            
            // Добавляем количество товаров в корзине и избранном для клиентов
            if (user.getRole() == User.UserRole.CUSTOMER) {
                model.addAttribute("cartCount", cartService.getCartCount(user.getId()));
                model.addAttribute("favoritesCount", favoriteService.getFavoritesCount(user.getId()));
            }
        }
        
        return "index";
    }
    
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
