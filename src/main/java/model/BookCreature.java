package model;

import lombok.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDate;

@Entity
@Table(name = "book_creature")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class BookCreature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //Значение поля должно быть больше 0, Значение этого поля должно быть уникальным, Значение этого поля должно генерироваться автоматически

    @NotBlank(message = "book name is empty")
    private String name; //Поле не может быть null, Строка не может быть пустой

    @Embedded
    private Coordinates coordinates; //Поле не может быть null

    private java.time.LocalDate creationDate; //Поле не может быть null, Значение этого поля должно генерироваться автоматически

    @Positive(message = "age is negative or null")
    private int age; //Значение поля должно быть больше 0

    @Enumerated(EnumType.STRING)
    private BookCreatureType creatureType; //Поле может быть null

    @ManyToOne
    @JoinColumn(name="creature_location_id")
    private MagicCity creatureLocation; //Поле может быть null

    @Positive(message = "attackLevel is negative or null")
    private float attackLevel; //Значение поля должно быть больше 0

    @Positive(message = "defenseLevel is negative or null")
    private int defenseLevel; //Значение поля должно быть больше 0

    @ManyToOne
    @JoinColumn(name="ring_id")
    private Ring ring; //Поле может быть null

    @PrePersist
    public void prePersist() {
        creationDate = LocalDate.now();
    }
}
