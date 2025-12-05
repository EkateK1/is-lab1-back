package services;

import db.ImportDB;
import db.ValidationDB;
import model.*;
import org.jboss.ejb3.annotation.TransactionTimeout;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.json.bind.Jsonb;
import javax.json.bind.JsonbBuilder;
import javax.transaction.Transactional;
import javax.validation.Validator;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Stateless
public class ImportService {

    @Inject
    ImportDB importDB;

    @Inject
    Validator validator;

    @Inject
    ValidationService validationService;

    @Inject
    MinIOService minIOService;

    @Transactional
    @TransactionTimeout(value = 5, unit = TimeUnit.SECONDS)
    public ImportHistory importData(String json, byte[] fileBytes, String originalFileName) throws Exception{
        List<BookCreature> creatures;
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

        String fileKey = null;
        boolean test1 = false;

        try{
            fileKey = minIOService.upload(fileBytes, originalFileName);
            if (test1) {
                throw new RuntimeException("test1 exception");
            }
            return saveImportData(creatures, fileKey);
        } catch (RuntimeException e){
            if (fileKey != null) {
                try {
                    minIOService.delete(fileKey);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        }

    }

    public ImportHistory saveImportData(List<BookCreature> creatures, String fileKey){
        try{
            for (BookCreature creature: creatures){
                if (creature.getCreatureLocation() != null) {
                    addNewCity(creature.getCreatureLocation());
                }
                if (creature.getRing() != null) {
                    addNewRing(creature.getRing());
                }
                addNewBook(creature);
            }

            ImportHistory importHistory = new ImportHistory();
            importHistory.setStatus(ImportStatus.SUCCESS);
            importHistory.setAddedBooksAmount(creatures.size());
            importHistory.setFileKey(fileKey);
            importHistory = saveImportHistory(importHistory);

            return importHistory;
        } catch (Exception e){
            throw e;
        }
    }

    public ImportHistory saveImportHistory(ImportHistory importHistory) {
        importDB.saveImportHistory(importHistory);
        return importHistory;
    }

    public List<ImportHistory> getAllImportHistory(){
        return importDB.getAllImportHistory();
    }

    public ImportHistory getImportHistoryById(Long id){
        return importDB.getImportHistoryById(id);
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
