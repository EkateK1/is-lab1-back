package model;

import lombok.*;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cache;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

@Entity
@Table(name = "ring")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Ring implements Comparable<Ring> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name; //Поле не может быть null, Строка не может быть пустой

    @Positive
    private Integer weight; //Значение поля должно быть больше 0, Поле не может быть null

    @Override
    public int compareTo(Ring other) {
        return Integer.compare(this.weight, other.weight);
    }
}
