package ru.kors.spring_security_example.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Заказ обязателен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @NotNull(message = "Автомобиль обязателен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @NotNull(message = "Количество обязательно")
    @Min(value = 1, message = "Количество должно быть больше 0")
    private Integer quantity;

    @NotNull(message = "Цена за единицу обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Цена за единицу должна быть больше 0")
    private BigDecimal unitPrice;

    @NotNull(message = "Общая цена обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Общая цена должна быть больше 0")
    private BigDecimal totalPrice;
}

