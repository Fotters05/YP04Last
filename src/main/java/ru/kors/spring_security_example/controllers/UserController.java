package ru.kors.spring_security_example.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.kors.spring_security_example.config.MyUserDetails;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.services.UserService;

import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String getAllUsers(Model model, Authentication authentication) {
        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
        User currentUser = userDetails.getUser();
        
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("user", currentUser);
        model.addAttribute("userRole", currentUser.getRole().name());
        return "users/list";
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String getUserById(@PathVariable Long id, Model model) {
        userService.getUserById(id).ifPresent(user -> model.addAttribute("user", user));
        return "users/detail";
    }
    
    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createUserForm(Model model) {
        model.addAttribute("user", new User());
        return "users/form";
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String createUser(@Valid @ModelAttribute("user") User user, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "users/form";
        }

        if (userService.existsByUsername(user.getUsername())) {
            result.rejectValue("username", "error.user", "Пользователь с таким именем уже существует");
            return "users/form";
        }

        if (userService.existsByEmail(user.getEmail())) {
            result.rejectValue("email", "error.user", "Пользователь с таким email уже существует");
            return "users/form";
        }

        userService.saveUser(user);
        return "redirect:/users";
    }
    
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editUserForm(@PathVariable Long id, Model model) {
        userService.getUserById(id).ifPresent(user -> model.addAttribute("user", user));
        return "users/form";
    }
    
    @PostMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateUser(@PathVariable Long id, @Valid @ModelAttribute("user") User user, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "users/form";
        }

        User existingUser = userService.getUserById(id).orElse(null);
        if (existingUser != null && !existingUser.getUsername().equals(user.getUsername())) {
            if (userService.existsByUsername(user.getUsername())) {
                result.rejectValue("username", "error.user", "Пользователь с таким именем уже существует");
                return "users/form";
            }
        }

        if (existingUser != null && !existingUser.getEmail().equals(user.getEmail())) {
            if (userService.existsByEmail(user.getEmail())) {
                result.rejectValue("email", "error.user", "Пользователь с таким email уже существует");
                return "users/form";
            }
        }

        user.setId(id);
        userService.saveUser(user);
        return "redirect:/users";
    }
    
    @GetMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/users";
    }
}

