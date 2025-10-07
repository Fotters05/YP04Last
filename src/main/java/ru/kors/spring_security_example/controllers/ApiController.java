package ru.kors.spring_security_example.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.kors.spring_security_example.models.Brand;
import ru.kors.spring_security_example.models.Category;
import ru.kors.spring_security_example.models.Model;
import ru.kors.spring_security_example.repository.BrandRepository;
import ru.kors.spring_security_example.repository.CategoryRepository;
import ru.kors.spring_security_example.repository.ModelRepository;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private ModelRepository modelRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @PostMapping("/brands")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> createBrand(@RequestParam String name) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (brandRepository.findByName(name).isPresent()) {
                response.put("success", false);
                response.put("message", "Бренд с таким названием уже существует");
                return ResponseEntity.badRequest().body(response);
            }

            Brand brand = new Brand();
            brand.setName(name);
            brand = brandRepository.save(brand);

            response.put("success", true);
            response.put("brand", brand);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Ошибка при создании бренда: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/models")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Transactional
    public ResponseEntity<Map<String, Object>> createModel(
            @RequestParam Long brandId,
            @RequestParam String name) {
        Map<String, Object> response = new HashMap<>();
        try {
            Brand brand = brandRepository.findById(brandId).orElse(null);
            if (brand == null) {
                response.put("success", false);
                response.put("message", "Бренд не найден");
                return ResponseEntity.badRequest().body(response);
            }

            if (modelRepository.findByName(name).isPresent()) {
                response.put("success", false);
                response.put("message", "Модель с таким названием уже существует");
                return ResponseEntity.badRequest().body(response);
            }

            Model model = new Model();
            model.setName(name);
            model.setBrand(brand);
            model.setYearFrom(2020);
            model.setYearTo(2025);
            model.setBodyType("Седан");
            model = modelRepository.save(model);

            Map<String, Object> modelData = new HashMap<>();
            modelData.put("id", model.getId());
            modelData.put("name", model.getName());
            modelData.put("brandName", brand.getName());
            
            response.put("success", true);
            response.put("model", modelData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("ERROR creating model: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Ошибка при создании модели: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> createCategory(
            @RequestParam String name,
            @RequestParam(required = false) String description) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (categoryRepository.findByName(name).isPresent()) {
                response.put("success", false);
                response.put("message", "Категория с таким названием уже существует");
                return ResponseEntity.badRequest().body(response);
            }

            Category category = new Category();
            category.setName(name);
            category.setDescription(description != null ? description : "Новая категория: " + name);
            category = categoryRepository.save(category);

            response.put("success", true);
            response.put("category", category);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Ошибка при создании категории: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
