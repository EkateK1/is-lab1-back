package services;

import db.ImportDB;
import db.ValidationDB;
import model.BookCreature;
import model.ImportHistory;
import model.MagicCity;
import model.Ring;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.json.bind.Jsonb;
import javax.json.bind.JsonbBuilder;
import javax.transaction.Transactional;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Stateless
public class ImportService {

    @Inject
    ImportDB importDB;

    @Inject
    Validator validator;

    @Inject
    ValidationService validationService;

    @Transactional
    public List<BookCreature> importData(String json) throws IllegalArgumentException{
        List<BookCreature> creatures = new ArrayList<>();
        try{
            Jsonb jsonb = JsonbBuilder.create();
            BookCreature[] arr = jsonb.fromJson(json, BookCreature[].class);
            creatures = Arrays.asList(arr);

            for (BookCreature creature : creatures) {
                validate(creature);
                String valid = validationService.validateAll(creature);
                if (!valid.isEmpty()) {throw new IllegalArgumentException(valid);}
            }

        } catch (Exception e){
            throw new IllegalArgumentException("Error with parsing: " + e);
        }

        for (BookCreature creature: creatures){
            if (creature.getCreatureLocation() != null) {
                addNewCity(creature.getCreatureLocation());
            }
            if (creature.getRing() != null) {
                addNewRing(creature.getRing());
            }
            addNewBook(creature);
        }
        return creatures;
    }

    public ImportHistory saveImportHistory(ImportHistory importHistory) {
        importDB.saveImportHistory(importHistory);
        return importHistory;
    }

    public List<ImportHistory> getAllImportHistory(){
        return importDB.getAllImportHistory();
    }

    private void addNewBook(BookCreature bookCreature){
        importDB.addNewBook(bookCreature);
    }

    private void addNewCity(MagicCity city){
        importDB.addNewCity(city);
    }

    private void addNewRing(Ring ring){
        importDB.addNewRing(ring);
    }

    private MagicCity findCityById(Long id) {
        return importDB.getCityById(id);
    }

    private Ring findRingById(Long id) {
        return importDB.getRingById(id);
    }

    private void validate(BookCreature creature) throws IllegalArgumentException {
        if (creature.getId() != null){
            throw new IllegalArgumentException("Импорт прерван: недопустимое значение поля bookCreature:id\n");
        }
        if (creature.getCreatureLocation() != null && creature.getCreatureLocation().getId() != null){
            MagicCity city = findCityById(creature.getRing().getId());
            if (city != creature.getCreatureLocation()){
                throw new IllegalArgumentException("Импорт прерван: объект city имеет другие параметры\n");
            }
        }
        if (creature.getRing() != null && creature.getRing().getId() != null){
            Ring ring = findRingById(creature.getRing().getId());
            if (ring != creature.getRing()){
                throw new IllegalArgumentException("Импорт прерван: объект ring имеет другие параметры\n");
            }
        }

        var valid = validator.validate(creature);
        if (!valid.isEmpty()){
            throw new IllegalArgumentException("Импорт прерван:\n" + valid);
        }

        if (creature.getCreatureLocation() != null){
            var validCity = validator.validate(creature.getCreatureLocation());
            if (!validCity.isEmpty()){
                throw new IllegalArgumentException("Импорт прерван:\n" + validCity);
            }
        }
        if (creature.getRing() != null){
            var validRing = validator.validate(creature.getRing());
            if (!validRing.isEmpty()){
                throw new IllegalArgumentException("Импорт прерван:\n" + validRing);
            }
        }
    }
}
