package ru.kors.spring_security_example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kors.spring_security_example.models.Car;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long> {
    @Query("SELECT c FROM Car c WHERE c.model.brand.id = :brandId")
    List<Car> findByBrandId(@Param("brandId") Long brandId);
    
    @Query("SELECT c FROM Car c WHERE c.model.id = :modelId")
    List<Car> findByModelId(@Param("modelId") Long modelId);
    
    @Query("SELECT c FROM Car c WHERE c.category.id = :categoryId")
    List<Car> findByCategoryId(@Param("categoryId") Long categoryId);
    
    @Query("SELECT c FROM Car c WHERE c.price BETWEEN :minPrice AND :maxPrice")
    List<Car> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    @Query("SELECT c FROM Car c WHERE c.year BETWEEN :minYear AND :maxYear")
    List<Car> findByYearRange(@Param("minYear") Integer minYear, @Param("maxYear") Integer maxYear);
    
    @Query("SELECT c FROM Car c WHERE c.mileage <= :maxMileage")
    List<Car> findByMaxMileage(@Param("maxMileage") Integer maxMileage);
    
    @Query("SELECT c FROM Car c WHERE c.color = :color")
    List<Car> findByColor(@Param("color") String color);
    
    @Query("SELECT c FROM Car c WHERE c.engineType = :engineType")
    List<Car> findByEngineType(@Param("engineType") String engineType);
    
    @Query("SELECT c FROM Car c WHERE c.transmission = :transmission")
    List<Car> findByTransmission(@Param("transmission") String transmission);
    
    @Query("SELECT c FROM Car c WHERE c.status = :status")
    List<Car> findByStatus(@Param("status") Car.CarStatus status);
    
    @Query("SELECT c FROM Car c WHERE c.seller.id = :sellerId")
    List<Car> findBySellerId(@Param("sellerId") Long sellerId);
    
    @Query("SELECT c FROM Car c LEFT JOIN FETCH c.model m LEFT JOIN FETCH m.brand LEFT JOIN FETCH c.category WHERE c.id = :id")
    Optional<Car> findByIdWithDetails(@Param("id") Long id);
    
    @Query("SELECT c FROM Car c LEFT JOIN FETCH c.model m LEFT JOIN FETCH m.brand LEFT JOIN FETCH c.category")
    List<Car> findAllWithDetails();
    
    @Query("SELECT COUNT(c) > 0 FROM Car c WHERE c.id = :id")
    boolean existsById(@Param("id") Long id);
}
