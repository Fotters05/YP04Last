package ru.kors.spring_security_example.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "models")
public class Model {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название модели обязательно")
    @Size(min = 1, max = 50, message = "Название модели должно содержать от 2 до 50 символов")
    private String name;

    @NotNull(message = "Марка обязательна")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Min(value = 1900, message = "Год выпуска не может быть меньше 1900")
    private Integer yearFrom;

    @Min(value = 1900, message = "Год выпуска не может быть меньше 1900")
    private Integer yearTo;

    @Size(max = 100, message = "Тип кузова не должен превышать 100 символов")
    private String bodyType;

    @Size(max = 500, message = "Описание не должно превышать 500 символов")
    private String description;

    @OneToMany(mappedBy = "model", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Car> cars;
}

