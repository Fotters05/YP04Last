package ru.kors.spring_security_example.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.services.UserService;

@Controller
@AllArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            Model model
    ) {
        try {
            if (result.hasErrors()) {
                return "register";
            }

            if (userService.existsByUsername(user.getUsername())) {
                result.rejectValue("username", "error.user", "Пользователь с таким именем уже существует");
                return "register";
            }

            if (userService.existsByEmail(user.getEmail())) {
                result.rejectValue("email", "error.user", "Пользователь с таким email уже существует");
                return "register";
            }

            userService.saveUser(user);
            model.addAttribute("message", "Регистрация прошла успешно!");
            return "login";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при регистрации: " + e.getMessage());
            return "register";
        }
    }
}
