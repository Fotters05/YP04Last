package ru.kors.spring_security_example.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kors.spring_security_example.models.*;
import ru.kors.spring_security_example.repository.BrandRepository;
import ru.kors.spring_security_example.repository.ModelRepository;
import ru.kors.spring_security_example.repository.CategoryRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.logging.Logger;

@Service
public class DataInitializationService implements CommandLineRunner {
    
    private static final Logger logger = Logger.getLogger(DataInitializationService.class.getName());
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CarService carService;
    
    @Autowired
    private BrandRepository brandRepository;
    
    @Autowired
    private ModelRepository modelRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        logger.info("Инициализация данных...");

        createAdminUser();

        createBrands();

        createModels();

        createCategories();

        createCars();
        
        logger.info("Инициализация данных завершена!");
    }
    
    private void createAdminUser() {
        if (!userService.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("Admin123!");
            admin.setEmail("admin@autoshop.ru");
            admin.setFirstName("Администратор");
            admin.setLastName("Системы");
            admin.setPhone("+71234567890");
            admin.setRole(User.UserRole.ADMIN);
            
            userService.saveUser(admin);
            logger.info("Создан администратор: admin");
        }
    }
    
    private void createBrands() {
        if (brandRepository.count() == 0) {
            String[] brands = {"Toyota", "BMW", "Mercedes-Benz", "Audi", "Volkswagen"};
            String[] countries = {"Япония", "Германия", "Германия", "Германия", "Германия"};
            
            for (int i = 0; i < brands.length; i++) {
                Brand brand = new Brand();
                brand.setName(brands[i]);
                brand.setCountry(countries[i]);
                brand.setDescription("Качественные автомобили от " + brands[i]);
                brandRepository.save(brand);
            }
            logger.info("Созданы марки автомобилей");
        }
    }
    
    private void createModels() {
        if (modelRepository.count() == 0) {
            Brand toyota = brandRepository.findByName("Toyota").orElse(null);
            Brand bmw = brandRepository.findByName("BMW").orElse(null);
            Brand mercedes = brandRepository.findByName("Mercedes-Benz").orElse(null);
            Brand audi = brandRepository.findByName("Audi").orElse(null);
            Brand volkswagen = brandRepository.findByName("Volkswagen").orElse(null);

            if (toyota != null) {
                createModel(toyota, "Camry", 2018, 2024, "Седан");
                createModel(toyota, "RAV4", 2019, 2024, "Кроссовер");
            }

            if (bmw != null) {
                createModel(bmw, "X5", 2019, 2024, "Кроссовер");
                createModel(bmw, "3 Series", 2019, 2024, "Седан");
            }

            if (mercedes != null) {
                createModel(mercedes, "C-Class", 2020, 2024, "Седан");
            }
            
            logger.info("Созданы модели автомобилей");
        }
    }
    
    private void createModel(Brand brand, String name, int yearFrom, int yearTo, String bodyType) {
        Model model = new Model();
        model.setName(name);
        model.setBrand(brand);
        model.setYearFrom(yearFrom);
        model.setYearTo(yearTo);
        model.setBodyType(bodyType);
        model.setDescription("Модель " + name + " от " + brand.getName());
        modelRepository.save(model);
    }
    
    private void createCategories() {
        if (categoryRepository.count() == 0) {
            String[] categories = {"Эконом", "Бизнес", "Премиум", "Кроссовер", "Спорткар"};
            String[] descriptions = {
                "Доступные автомобили для повседневного использования",
                "Комфортабельные автомобили для бизнеса",
                "Роскошные автомобили премиум-класса",
                "Универсальные кроссоверы для города и бездорожья",
                "Спортивные автомобили для любителей скорости"
            };
            
            for (int i = 0; i < categories.length; i++) {
                Category category = new Category();
                category.setName(categories[i]);
                category.setDescription(descriptions[i]);
                categoryRepository.save(category);
            }
            logger.info("Созданы категории автомобилей");
        }
    }
    
    private void createCars() {
        if (carService.getAllCars().isEmpty()) {
            Model toyotaCamry = modelRepository.findByName("Camry").orElse(null);
            Model toyotaRAV4 = modelRepository.findByName("RAV4").orElse(null);
            Model bmwX5 = modelRepository.findByName("X5").orElse(null);
            Model bmw3Series = modelRepository.findByName("3 Series").orElse(null);
            Model mercedesCClass = modelRepository.findByName("C-Class").orElse(null);
            
            Category economy = categoryRepository.findByName("Эконом").orElse(null);
            Category business = categoryRepository.findByName("Бизнес").orElse(null);
            Category premium = categoryRepository.findByName("Премиум").orElse(null);
            Category crossover = categoryRepository.findByName("Кроссовер").orElse(null);
            
            User admin = userService.getUserByUsername("admin").orElse(null);

            if (toyotaCamry != null && economy != null && admin != null) {
                createCar(toyotaCamry, economy, admin, 2020, 45000, "Белый", "Бензин", 2.5, 180, "Автомат", "Передний", "Отличное состояние, один владелец");
            }
            
            if (toyotaRAV4 != null && crossover != null && admin != null) {
                createCar(toyotaRAV4, crossover, admin, 2021, 32000, "Серый", "Бензин", 2.0, 150, "Автомат", "Полный", "Комплектация Comfort, сервисная книжка");
            }
            
            if (bmwX5 != null && premium != null && admin != null) {
                createCar(bmwX5, premium, admin, 2022, 15000, "Черный", "Бензин", 3.0, 340, "Автомат", "Полный", "M-пакет, кожаный салон, навигация");
            }
            
            if (bmw3Series != null && business != null && admin != null) {
                createCar(bmw3Series, business, admin, 2021, 28000, "Синий", "Бензин", 2.0, 184, "Автомат", "Задний", "Спортивная подвеска, ксенон");
            }
            
            if (mercedesCClass != null && premium != null && admin != null) {
                createCar(mercedesCClass, premium, admin, 2023, 8000, "Белый", "Бензин", 2.0, 204, "Автомат", "Задний", "AMG-пакет, панорамная крыша");
            }
            
            logger.info("Созданы 5 автомобилей");
        }
    }
    
    private void createCar(Model model, Category category, User seller, int year, int mileage,
                          String color, String engineType, double engineVolume, int horsepower,
                          String transmission, String driveType, String description) {
        Car car = new Car();
        car.setModel(model);
        car.setCategory(category);
        car.setSeller(seller);
        car.setYear(year);
        car.setMileage(mileage);
        car.setColor(color);
        car.setEngineType(engineType);
        car.setEngineVolume(engineVolume);
        car.setHorsepower(horsepower);
        car.setTransmission(transmission);
        car.setDriveType(driveType);
        car.setDescription(description);
        car.setStatus(Car.CarStatus.AVAILABLE);

        String brandName = getBrandName(model);
        BigDecimal price = calculatePrice(brandName, year, horsepower);
        car.setPrice(price);
        
        Car savedCar = carService.saveCar(car);
        logger.info(String.format("Создан автомобиль с ID %d: %s %s %d года за %s руб.", 
                   savedCar.getId(), model.getBrand().getName(), model.getName(), year, price));
    }
    
    private String getBrandName(Model model) {
        Brand brand = brandRepository.findById(model.getBrand().getId()).orElse(null);
        return brand != null ? brand.getName() : "Unknown";
    }
    
    private BigDecimal calculatePrice(String brandName, int year, int horsepower) {
        BigDecimal basePrice = new BigDecimal("1000000"); // 1 млн рублей

        double brandMultiplier = 1.0;
        switch (brandName) {
            case "Toyota": brandMultiplier = 1.0; break;
            case "BMW": brandMultiplier = 1.5; break;
            case "Mercedes-Benz": brandMultiplier = 1.8; break;
            case "Audi": brandMultiplier = 1.6; break;
            case "Volkswagen": brandMultiplier = 1.2; break;
        }

        double yearMultiplier = 1.0 + (2024 - year) * 0.1;

        double powerMultiplier = 1.0 + (horsepower - 150) * 0.01;
        
        double finalPrice = basePrice.doubleValue() * brandMultiplier * yearMultiplier * powerMultiplier;
        return new BigDecimal(String.valueOf(Math.round(finalPrice)));
    }
}
