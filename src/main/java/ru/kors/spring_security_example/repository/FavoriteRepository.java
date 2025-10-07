package ru.kors.spring_security_example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kors.spring_security_example.models.Favorite;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    @Query("SELECT f FROM Favorite f WHERE f.user.id = :userId")
    List<Favorite> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT f FROM Favorite f WHERE f.user.id = :userId AND f.car.id = :carId")
    Optional<Favorite> findByUserIdAndCarId(@Param("userId") Long userId, @Param("carId") Long carId);
    
    @Query("SELECT COUNT(f) FROM Favorite f WHERE f.user.id = :userId")
    Long countByUserId(@Param("userId") Long userId);
    
    @Modifying
    @Query("DELETE FROM Favorite f WHERE f.user.id = :userId AND f.car.id = :carId")
    void deleteByUserIdAndCarId(@Param("userId") Long userId, @Param("carId") Long carId);
}
