package ru.kors.spring_security_example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kors.spring_security_example.models.Brand;

import java.util.List;
import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    Optional<Brand> findByName(String name);
    boolean existsByName(String name);
    
    @Query("SELECT b FROM Brand b WHERE b.name LIKE %:name%")
    List<Brand> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT b FROM Brand b WHERE b.country = :country")
    List<Brand> findByCountry(@Param("country") String country);
}

