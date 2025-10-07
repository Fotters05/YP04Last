package ru.kors.spring_security_example.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kors.spring_security_example.config.MyUserDetails;
import ru.kors.spring_security_example.models.Car;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.services.CarService;
import ru.kors.spring_security_example.services.CartService;
import ru.kors.spring_security_example.services.FavoriteService;
import ru.kors.spring_security_example.models.Category;
import ru.kors.spring_security_example.models.Brand;
import ru.kors.spring_security_example.repository.ModelRepository;
import ru.kors.spring_security_example.repository.CategoryRepository;
import ru.kors.spring_security_example.repository.BrandRepository;
import ru.kors.spring_security_example.repository.CarRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cars")
public class CarController {
    
    @Autowired
    private CarService carService;
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private FavoriteService favoriteService;
    
    @Autowired
    private ModelRepository modelRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private BrandRepository brandRepository;
    
    @Autowired
    private CarRepository carRepository;
    
    @GetMapping
    public String getAllCars(Model model, Authentication authentication) {
        List<Car> cars = carService.getAllCars();
        System.err.println("Total cars in database: " + cars.size());
        for (Car car : cars) {
            System.err.println("Car ID: " + car.getId() + ", Model: " + (car.getModel() != null ? car.getModel().getName() : "null"));
        }
        
        model.addAttribute("cars", cars);
        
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
        
        return "cars/list";
    }
    
    @GetMapping("/{id}")
    public String getCarById(@PathVariable Long id, Model model, Authentication authentication) {
        carService.getCarById(id).ifPresent(car -> model.addAttribute("car", car));
        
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
        
        return "cars/detail";
    }
    
    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String createCarForm(Model model, Authentication authentication) {
        model.addAttribute("car", new Car());
        model.addAttribute("models", modelRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            model.addAttribute("user", user);
            model.addAttribute("userRole", user.getRole().name());
        }
        
        return "cars/form";
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String createCar(@ModelAttribute Car car, 
                           @RequestParam Long modelId,
                           @RequestParam Long categoryId,
                           Authentication authentication) {
        try {
            // Устанавливаем продавца как текущего пользователя
            if (authentication != null && authentication.isAuthenticated()) {
                MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
                User user = userDetails.getUser();
                car.setSeller(user);
            }
            
            // Устанавливаем модель и категорию по ID
            ru.kors.spring_security_example.models.Model model = modelRepository.findById(modelId).orElse(null);
            Category category = categoryRepository.findById(categoryId).orElse(null);
            
            if (model == null) {
                System.err.println("Model not found with id: " + modelId);
                return "redirect:/cars/new?error=model_not_found";
            }
            
            if (category == null) {
                System.err.println("Category not found with id: " + categoryId);
                return "redirect:/cars/new?error=category_not_found";
            }
            
            car.setModel(model);
            car.setCategory(category);
            
            // Устанавливаем статус
            car.setStatus(Car.CarStatus.AVAILABLE);
            
            carService.saveCar(car);
            return "redirect:/cars";
        } catch (Exception e) {
            System.err.println("Error creating car: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/cars/new?error=true";
        }
    }
    
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String editCarForm(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<Car> carOptional = carService.getCarById(id);
        if (carOptional.isEmpty()) {
            return "redirect:/cars?error=car_not_found";
        }
        
        Car car = carOptional.get();
        model.addAttribute("car", car);
        model.addAttribute("models", modelRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            model.addAttribute("user", user);
            model.addAttribute("userRole", user.getRole().name());
        }
        
        return "cars/form";
    }
    
    @PostMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String updateCar(@PathVariable Long id, 
                           @ModelAttribute Car car,
                           @RequestParam Long modelId,
                           @RequestParam Long categoryId,
                           Authentication authentication) {
        try {
            // Получаем существующий автомобиль
            Car existingCar = carService.getCarById(id).orElse(null);
            if (existingCar == null) {
                return "redirect:/cars?error=notfound";
            }
            
            // Устанавливаем модель и категорию по ID
            ru.kors.spring_security_example.models.Model model = modelRepository.findById(modelId).orElse(null);
            Category category = categoryRepository.findById(categoryId).orElse(null);
            
            if (model == null) {
                System.err.println("Model not found with id: " + modelId);
                return "redirect:/cars/" + id + "/edit?error=model_not_found";
            }
            
            if (category == null) {
                System.err.println("Category not found with id: " + categoryId);
                return "redirect:/cars/" + id + "/edit?error=category_not_found";
            }
            
            // Сохраняем существующие данные
            car.setId(id);
            car.setSeller(existingCar.getSeller());
            car.setStatus(existingCar.getStatus());
            car.setModel(model);
            car.setCategory(category);
            
            carService.saveCar(car);
            return "redirect:/cars";
        } catch (Exception e) {
            System.err.println("Error updating car: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/cars/" + id + "/edit?error=true";
        }
    }
    
    @GetMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteCar(@PathVariable Long id) {
        try {
            carService.deleteCar(id);
            return "redirect:/cars";
        } catch (Exception e) {
            System.err.println("Error deleting car: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/cars?error=delete_failed";
        }
    }
    
    @GetMapping("/debug")
    public String debugCars(Model model) {
        System.err.println("=== DEBUG: Starting car debug ===");
        try {
            List<Car> cars = carService.getAllCars();
            System.err.println("Total cars found: " + cars.size());
            
            for (Car car : cars) {
                System.err.println("Car ID: " + car.getId());
                try {
                    System.err.println("  Model: " + (car.getModel() != null ? car.getModel().getName() : "null"));
                    if (car.getModel() != null && car.getModel().getBrand() != null) {
                        System.err.println("  Brand: " + car.getModel().getBrand().getName());
                    }
                    System.err.println("  Category: " + (car.getCategory() != null ? car.getCategory().getName() : "null"));
                } catch (Exception e) {
                    System.err.println("  Error accessing car details: " + e.getMessage());
                }
            }
            System.err.println("=== END DEBUG ===");
            model.addAttribute("cars", cars);
            return "cars/list";
        } catch (Exception e) {
            System.err.println("=== DEBUG ERROR ===");
            System.err.println("Error in debug: " + e.getMessage());
            e.printStackTrace();
            return "error";
        }
    }
}
