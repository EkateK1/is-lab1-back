package model;

import lombok.*;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cache;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "city")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class MagicCity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name; //Поле не может быть null, Строка не может быть пустой

    @Positive
    private Double area; //Значение поля должно быть больше 0, Поле не может быть null

    @Positive
    private int population; //Значение поля должно быть больше 0

    @NotNull
    private java.time.LocalDateTime establishmentDate;

    @Enumerated(EnumType.STRING)
    private BookCreatureType governor; //Поле не может быть null

    @NotNull
    private Boolean capital; //Поле не может быть null

    @Positive
    private long populationDensity; //Значение поля должно быть больше 0

    @PrePersist
    public void prePersist() {
        establishmentDate = LocalDateTime.now();
    }
}
