package services;

import db.ValidationDB;
import model.BookCreature;
import model.Coordinates;
import model.MagicCity;
import model.Ring;

import javax.ejb.Stateless;
import javax.inject.Inject;
import java.util.List;

@Stateless
public class ValidationService {

    @Inject
    ValidationDB validationDB;

    public String validateAll(BookCreature bookCreature) {
        String res = "";
        res += validateName(bookCreature);
        if (bookCreature.getRing() != null) {
            res += validateRing(bookCreature.getRing());
            res += validateRingName(bookCreature.getRing());
        }
        if (bookCreature.getCoordinates() != null) {
            res += validateCoordinate(bookCreature);
        }
        if (bookCreature.getCreatureLocation() != null) {
            res += validateCityName(bookCreature.getCreatureLocation());
        }
        res += validateCreationType(bookCreature);
        return res;
        //return "";
    }

    // Имя существа должно быть уникальным в пределах одного MagicCity
    public String validateName(BookCreature creature) {
        BookCreature bookCreature = validationDB.validateName(creature);
        if (bookCreature == null) {
            return "";
        }
        return "Имя существа должно быть уникальным в пределах одного MagicCity\n";
    }

    // Один ring может быть привязан не более чем к 10 существам
    public String validateRing(Ring ring) {
        List<BookCreature> list = validationDB.validateRing(ring);
        if (list == null || list.isEmpty() || list.size() < 10){
            return "";
        }
        return "Один ring может быть привязан не более чем к 10 существам\n";
    }

    // Пара координат (x, y) должна быть уникальна среди всех существ
    public String validateCoordinate(BookCreature creature) {
        BookCreature bookCreature = validationDB.validateCoordinates(creature);
        if (bookCreature == null) {
            return "";
        }
        return "Пара координат (x, y) должна быть уникальна среди всех существ\n";
    }

    // BookCreature.creatureType должно совпадать с MagicCity.governor, если существо размещено в этом городе
    public String validateCreationType(BookCreature creature) {
        if (creature.getCreatureLocation() == null) {return "";}
        if (creature.getCreatureType() == creature.getCreatureLocation().getGovernor()) {return "";}
        return "BookCreature.creatureType должно совпадать с MagicCity.governor, если существо размещено в этом городе\n";
    }

    //Название города должно быть уникальным
    public String validateCityName(MagicCity city) {
        if (validationDB.validateCity(city) == null) {return "";}
        return "Название города должно быть уникальным\n";
    }

    //Название кольца должно быть уникальным
    public String validateRingName(Ring ring) {
        if (validationDB.validateRingName(ring) == null) {return "";}
        return "Название кольца должно быть уникальным\n";
    }
}
