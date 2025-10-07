package ru.kors.spring_security_example.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.kors.spring_security_example.config.MyUserDetails;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.services.FavoriteService;
import ru.kors.spring_security_example.services.CarService;

import java.util.logging.Logger;

@Controller
@RequestMapping("/favorites")
public class FavoriteController {
    
    private static final Logger logger = Logger.getLogger(FavoriteController.class.getName());
    
    @Autowired
    private FavoriteService favoriteService;
    
    @Autowired
    private CarService carService;
    
    @GetMapping
    public String getFavorites(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            
            model.addAttribute("favorites", favoriteService.getFavoritesByUser(user.getId()));
            model.addAttribute("user", user);
            model.addAttribute("userRole", user.getRole().name());
        }
        return "favorites/list";
    }
    
    @GetMapping("/add/{carId}")
    public String addToFavorites(@PathVariable Long carId, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            if (authentication != null && authentication.isAuthenticated()) {
                MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
                User user = userDetails.getUser();
                
                logger.info("Adding car " + carId + " to favorites for user " + user.getUsername());
                
                carService.getCarById(carId).ifPresent(car -> {
                    favoriteService.addToFavorites(user, car);
                    logger.info("Car " + carId + " added to favorites for user " + user.getUsername());
                    redirectAttributes.addFlashAttribute("message", "Автомобиль добавлен в избранное!");
                });
            } else {
                logger.warning("Unauthenticated user tried to add car to favorites");
                redirectAttributes.addFlashAttribute("error", "Необходимо войти в систему");
            }
        } catch (Exception e) {
            logger.severe("Error adding car to favorites: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Ошибка при добавлении в избранное: " + e.getMessage());
        }
        return "redirect:/cars";
    }
    
    @GetMapping("/remove/{carId}")
    public String removeFromFavorites(@PathVariable Long carId, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            
            favoriteService.removeFromFavorites(user.getId(), carId);
        }
        return "redirect:/favorites";
    }
}
