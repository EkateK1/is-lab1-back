package model;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Coordinates {
    @NotNull
    private Long x; //Поле не может быть null
    private int y;
}
