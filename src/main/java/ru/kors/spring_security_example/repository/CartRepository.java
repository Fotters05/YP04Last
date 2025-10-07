package ru.kors.spring_security_example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kors.spring_security_example.models.Cart;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    @Query("SELECT c FROM Cart c WHERE c.user.id = :userId")
    List<Cart> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT c FROM Cart c WHERE c.user.id = :userId AND c.car.id = :carId")
    Optional<Cart> findByUserIdAndCarId(@Param("userId") Long userId, @Param("carId") Long carId);
    
    @Query("SELECT COUNT(c) FROM Cart c WHERE c.user.id = :userId")
    Long countByUserId(@Param("userId") Long userId);
    
    @Modifying
    @Query("DELETE FROM Cart c WHERE c.user.id = :userId AND c.car.id = :carId")
    void deleteByUserIdAndCarId(@Param("userId") Long userId, @Param("carId") Long carId);
}
