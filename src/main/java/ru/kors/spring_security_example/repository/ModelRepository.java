package ru.kors.spring_security_example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kors.spring_security_example.models.Model;

import java.util.List;
import java.util.Optional;

public interface ModelRepository extends JpaRepository<Model, Long> {
    Optional<Model> findByName(String name);
    @Query("SELECT m FROM Model m WHERE m.brand.id = :brandId")
    List<Model> findByBrandId(@Param("brandId") Long brandId);
    
    @Query("SELECT m FROM Model m WHERE m.name LIKE %:name%")
    List<Model> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT m FROM Model m WHERE m.yearFrom <= :year AND m.yearTo >= :year")
    List<Model> findByYear(@Param("year") Integer year);
    
    @Query("SELECT m FROM Model m WHERE m.bodyType = :bodyType")
    List<Model> findByBodyType(@Param("bodyType") String bodyType);
}
