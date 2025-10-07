package ru.kors.spring_security_example.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kors.spring_security_example.models.Favorite;
import ru.kors.spring_security_example.models.Car;
import ru.kors.spring_security_example.models.User;
import ru.kors.spring_security_example.repository.FavoriteRepository;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
@Transactional
public class FavoriteService {
    
    private static final Logger logger = Logger.getLogger(FavoriteService.class.getName());
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    public List<Favorite> getFavoritesByUser(Long userId) {
        return favoriteRepository.findByUserId(userId);
    }
    
    public void addToFavorites(User user, Car car) {
        try {
            logger.info("Adding car " + car.getId() + " to favorites for user " + user.getId());
            Optional<Favorite> existingFavorite = favoriteRepository.findByUserIdAndCarId(user.getId(), car.getId());
            if (existingFavorite.isEmpty()) {
                Favorite favorite = new Favorite();
                favorite.setUser(user);
                favorite.setCar(car);
                favoriteRepository.save(favorite);
                logger.info("Car " + car.getId() + " successfully added to favorites for user " + user.getId());
            } else {
                logger.info("Car " + car.getId() + " already in favorites for user " + user.getId());
            }
        } catch (Exception e) {
            logger.severe("Error adding car to favorites: " + e.getMessage());
            throw e;
        }
    }
    
    public void removeFromFavorites(Long userId, Long carId) {
        favoriteRepository.deleteByUserIdAndCarId(userId, carId);
    }
    
    public Long getFavoritesCount(Long userId) {
        return favoriteRepository.countByUserId(userId);
    }
    
    public boolean isFavorite(Long userId, Long carId) {
        return favoriteRepository.findByUserIdAndCarId(userId, carId).isPresent();
    }
}
