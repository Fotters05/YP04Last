package ru.kors.spring_security_example.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class UserService {
    
    private static final Logger logger = Logger.getLogger(UserService.class.getName());
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public List<User> getUsersByRole(User.UserRole role) {
        return userRepository.findByRole(role);
    }
    
    public List<User> searchUsersByName(String name) {
        return userRepository.findByNameContaining(name);
    }
    
    public User saveUser(User user) {
        try {
            logger.info("Saving user: " + user.getUsername());
            
            if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
                logger.info("Encoding password for user: " + user.getUsername());
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            
            User savedUser = userRepository.save(user);
            logger.info("User saved successfully with ID: " + savedUser.getId());
            return savedUser;
        } catch (Exception e) {
            logger.severe("Error saving user: " + e.getMessage());
            throw e;
        }
    }
    
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
