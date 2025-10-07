package ru.kors.spring_security_example.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cars")
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "car_seq")
    @SequenceGenerator(name = "car_seq", sequenceName = "car_sequence", allocationSize = 1)
    private Long id;

    @NotNull(message = "Модель обязательна")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private Model model;

    @NotNull(message = "Категория обязательна")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @NotNull(message = "Цена обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Цена должна быть больше 0")
    @DecimalMax(value = "999999999.99", message = "Цена не должна превышать 999,999,999.99")
    private BigDecimal price;

    @NotNull(message = "Год выпуска обязателен")
    @Min(value = 1900, message = "Год выпуска не может быть меньше 1900")
    @Max(value = 2030, message = "Год выпуска не может быть больше 2030")
    private Integer year;

    @NotNull(message = "Пробег обязателен")
    @Min(value = 0, message = "Пробег не может быть отрицательным")
    private Integer mileage;

    @NotBlank(message = "Цвет обязателен")
    @Size(min = 2, max = 30, message = "Цвет должен содержать от 2 до 30 символов")
    private String color;

    @NotBlank(message = "Тип двигателя обязателен")
    @Size(min = 2, max = 50, message = "Тип двигателя должен содержать от 2 до 50 символов")
    private String engineType;

    @NotNull(message = "Объем двигателя обязателен")
    @DecimalMin(value = "0.1", message = "Объем двигателя должен быть больше 0.1")
    @DecimalMax(value = "10.0", message = "Объем двигателя не должен превышать 10.0")
    private Double engineVolume;

    @NotNull(message = "Мощность обязательна")
    @Min(value = 1, message = "Мощность должна быть больше 0")
    @Max(value = 2000, message = "Мощность не должна превышать 2000 л.с.")
    private Integer horsepower;

    @NotBlank(message = "Тип коробки передач обязателен")
    @Size(min = 2, max = 30, message = "Тип коробки передач должен содержать от 2 до 30 символов")
    private String transmission;

    @NotBlank(message = "Тип привода обязателен")
    @Size(min = 2, max = 30, message = "Тип привода должен содержать от 2 до 30 символов")
    private String driveType;


    @Size(max = 1000, message = "Описание не должно превышать 1000 символов")
    private String description;

    @Size(max = 500, message = "URL фото не должен превышать 500 символов")
    private String imageUrl;

    @NotNull(message = "Статус обязателен")
    @Enumerated(EnumType.STRING)
    private CarStatus status = CarStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private User seller;

    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;



    public enum CarStatus {
        AVAILABLE, SOLD, RESERVED, MAINTENANCE
    }
}
