package subj_area;

public class BookCreature {
    private long id; //Значение поля должно быть больше 0, Значение этого поля должно быть уникальным, Значение этого поля должно генерироваться автоматически
    private String name; //Поле не может быть null, Строка не может быть пустой
    private Coordinates coordinates; //Поле не может быть null
    private java.time.LocalDate creationDate; //Поле не может быть null, Значение этого поля должно генерироваться автоматически
    private int age; //Значение поля должно быть больше 0
    private BookCreatureType creatureType; //Поле может быть null
    private MagicCity creatureLocation; //Поле может быть null
    private float attackLevel; //Значение поля должно быть больше 0
    private int defenseLevel; //Значение поля должно быть больше 0
    private Ring ring; //Поле может быть null
}
