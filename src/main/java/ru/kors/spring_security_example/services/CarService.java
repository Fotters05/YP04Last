package ru.kors.spring_security_example.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kors.spring_security_example.models.Car;
import ru.kors.spring_security_example.repository.CarRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CarService {
    
    @Autowired
    private CarRepository carRepository;
    
    public List<Car> getAllCars() {
        return carRepository.findAllWithDetails();
    }
    
    @Transactional(readOnly = true)
    public Optional<Car> getCarById(Long id) {
        System.err.println("CarService.getCarById called with id: " + id);
        Optional<Car> result = carRepository.findByIdWithDetails(id);
        System.err.println("Car found: " + result.isPresent());
        return result;
    }
    
    public List<Car> getCarsByBrand(Long brandId) {
        return carRepository.findByBrandId(brandId);
    }
    
    public List<Car> getCarsByModel(Long modelId) {
        return carRepository.findByModelId(modelId);
    }
    
    public List<Car> getCarsByCategory(Long categoryId) {
        return carRepository.findByCategoryId(categoryId);
    }
    
    public List<Car> getCarsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return carRepository.findByPriceRange(minPrice, maxPrice);
    }
    
    public List<Car> getCarsByYearRange(Integer minYear, Integer maxYear) {
        return carRepository.findByYearRange(minYear, maxYear);
    }
    
    public List<Car> getCarsByMaxMileage(Integer maxMileage) {
        return carRepository.findByMaxMileage(maxMileage);
    }
    
    public List<Car> getCarsByColor(String color) {
        return carRepository.findByColor(color);
    }
    
    public List<Car> getCarsByEngineType(String engineType) {
        return carRepository.findByEngineType(engineType);
    }
    
    public List<Car> getCarsByTransmission(String transmission) {
        return carRepository.findByTransmission(transmission);
    }
    
    public List<Car> getCarsByStatus(Car.CarStatus status) {
        return carRepository.findByStatus(status);
    }
    
    public List<Car> getCarsBySeller(Long sellerId) {
        return carRepository.findBySellerId(sellerId);
    }
    
    public Car saveCar(Car car) {
        return carRepository.save(car);
    }
    
    public void deleteCar(Long id) {
        carRepository.deleteById(id);
    }
}
