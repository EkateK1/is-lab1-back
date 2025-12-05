package API;

import model.*;
import services.BookCreatureService;

import javax.ejb.EJBException;
import javax.inject.Inject;
import javax.json.Json;
import javax.json.JsonArrayBuilder;
import javax.json.JsonObject;
import javax.json.JsonObjectBuilder;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
import services.ImportService;
import services.MinIOService;
import services.ValidationService;

@Path("/book")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookCreatureResource {

    @Inject
    BookCreatureService bookCreatureService;
    @Inject
    ImportService importService;
    @Inject
    ValidationService validationService;
    @Inject
    MinIOService minIOService;

    @POST
    @Path("/import")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response import_data(MultipartFormDataInput input) {
        try {
            Map<String, List<InputPart>> form = input.getFormDataMap();
            List<InputPart> files = form.get("file");

            if (files == null || files.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("No file part named 'file'")
                        .build();
            }

            InputPart filePart = files.get(0);
            String contentDisposition = filePart.getHeaders().getFirst("Content-Disposition");
            String originalName = extractFileName(contentDisposition);

            InputStream is = filePart.getBody(InputStream.class, BookCreature.class);
            byte[] fileBytes = is.readAllBytes();

            String json = new String(fileBytes, StandardCharsets.UTF_8);

            ImportHistory importHistory = importService.importData(json, fileBytes, originalName);

            return Response.status(Response.Status.OK)
                    .entity(buildResponseMessageWithImportHistory("Imported", importHistory))
                    .build();

        } catch (EJBException e) {
            Throwable cause = e.getCause();
            if (cause instanceof IllegalArgumentException) {
                ImportHistory importHistory = createFailedImportHistory();
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(buildResponseMessageWithImportHistory(cause.getMessage(), importHistory))
                        .build();
            }
            ImportHistory importHistory = createFailedImportHistory();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessageWithImportHistory("Import failed", importHistory))
                    .build();
        } catch (Exception e) {
            ImportHistory importHistory = createFailedImportHistory();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessageWithImportHistory("Import failed", importHistory))
                    .build();
        }
    }

    private ImportHistory createFailedImportHistory() {
        ImportHistory importHistory = new ImportHistory();
        importHistory.setStatus(ImportStatus.FAILED);
        importHistory.setAddedBooksAmount(null);
        importHistory.setFileKey(null);
        importHistory = importService.saveImportHistory(importHistory);
        return importHistory;
    }

    @GET
    @Path("/import_history")
    public Response importHistory() {
        List<ImportHistory> list = importService.getAllImportHistory();
        if (list != null) {
            return Response.status(Response.Status.OK)
                    .entity(buildResponseWithImportArr(list, "import_history"))
                    .build();

        } else {

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Import history arr wasn't got", null))
                    .build();
        }
    }

    @GET
    @Path("/import/{id}/download_url")
    public Response getDownloadUrl(@PathParam("id") Long id) {
        ImportHistory ih = importService.getImportHistoryById(id);

        if (ih == null || ih.getFileKey() == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Import or file not found")
                    .build();
        }

        URL url = minIOService.generateDownloadUrl(ih.getFileKey());

        JsonObject json = Json.createObjectBuilder()
                .add("url", url.toString())
                .build();

        return Response.ok(json).build();
    }

    @GET
    @Path("/data")
    public Response data() {
        List<BookCreature> list = bookCreatureService.getAllBooks();
        if (list != null) {

            return Response.status(Response.Status.OK)
                    .entity(buildResponseWithArr(list, "books"))
                    .build();

        } else {

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Books arr wasn't got", null))
                    .build();
        }
    }

    @POST
    @Path("/create")
    public Response create(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        String valid = validationService.validateAll(bookCreature);
        if (!valid.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildResponseMessage(valid, bookCreature))
                    .build();
        }
        bookCreature = bookCreatureService.creation(bookCreature);
        if (bookCreature != null) {
            return Response.status(Response.Status.OK)
                    .entity(buildResponseMessage("Successful creation", bookCreature))
                    .build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("New book wasn't created", null))
                    .build();
        }
    }

    @POST
    @Path("/modify")
    public Response modify(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {

        String valid = validationService.validateAll(bookCreature);
        if (!valid.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildResponseMessage(valid, bookCreature))
                    .build();
        }

        var res = bookCreatureService.modify(bookCreature);

        if (res){
            return Response.status(Response.Status.OK)
                    .entity(buildResponseMessage("Successful modification", bookCreature))
                    .build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Book wasn't changed", null))
                    .build();
        }

    }

    @DELETE
    @Path("/delete_book")
    public Response delete_book(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        try{
            var res = bookCreatureService.deleteBook(bookCreature);
            if (res){
                return Response.status(Response.Status.OK)
                        .entity(buildResponseMessage("Successful deleting", null))
                        .build();
            } else {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(buildResponseMessage("Book wasn't deleted", null))
                        .build();
            }
        } catch (Exception ex){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Book wasn't deleted", null))
                    .build();
        }
    }

    @DELETE
    @Path("/delete_city")
    public Response delete_city(@NotNull(message = "Body is null") @Valid MagicCity city) {
        return Response.status(Response.Status.OK).entity(city).build();
    }

    @DELETE
    @Path("/delete_ring")
    public Response delete_ring(@NotNull(message = "Body is null") @Valid Ring ring) {
        return Response.status(Response.Status.OK).entity(ring).build();
    }

    @POST
    @Path("/rings_less_than_given")
    public Response ringsLessThanGiven(@NotNull(message = "Body is null") @Valid Ring ring) {
        List<BookCreature> list = bookCreatureService.getBooksByRingsRule(ring);
        if (list != null) {

            return Response.status(Response.Status.OK)
                    .entity(buildResponseWithArr(list, "books with ring less than given"))
                    .build();

        } else {

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Books arr wasn't got", null))
                    .build();
        }
    }

    @GET
    @Path("/names/{substr}")
    public Response names(@NotNull(message = "Body is null") @PathParam("substr") String substr) {
        List<BookCreature> list = bookCreatureService.getBooksByNameRule(substr);
        if (list != null) {

            return Response.status(Response.Status.OK)
                    .entity(buildResponseWithArr(list, "books with names starting with substr"))
                    .build();

        } else {

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Books arr wasn't got", null))
                    .build();
        }
    }

    @GET
    @Path("/attackLevels/{value}")
    public Response attackLevels(@NotNull(message = "Body is null") @PathParam("value") float value) {
        List<BookCreature> list = bookCreatureService.getBooksByAttackLevelRule(value);
        if (list != null) {
            return Response.status(Response.Status.OK)
                    .entity(buildResponseWithArr(list, "books with attackLevel more than value"))
                    .build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Books arr wasn't got", null))
                    .build();
        }
    }

    @GET
    @Path("/rings_exchange")
    public Response ringsExchange(@NotNull(message = "Body is null") @QueryParam("id1") long id1, @NotNull(message = "Body is null") @QueryParam("id2") long id2) {
        List<BookCreature> res = bookCreatureService.exchangeRings(id1, id2);
        if (res != null) {
            return Response.status(Response.Status.OK)
                    .entity(buildResponseWithArr(res, "books with attackLevel more than value"))
                    .build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Books not in DB", null))
                    .build();
        }
    }

    @DELETE
    @Path("/cities_destroy/{new_city_id}")
    public Response citiesDestroy(@NotNull(message = "Body is null") @PathParam("new_city_id") long new_city_id) {
        var res = bookCreatureService.elfCitiesDestroy(new_city_id);
        if (res){
            return Response.status(Response.Status.OK)
                    .entity(buildResponseMessage("Successful deleting", null))
                    .build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(buildResponseMessage("Cities wasn't deleted", null))
                    .build();
        }
    }

    private String extractFileName(String contentDisposition) {
        if (contentDisposition == null) return "upload.json";
        for (String part : contentDisposition.split(";")) {
            part = part.trim();
            if (part.startsWith("filename")) {
                return part.substring(part.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return "upload.json";
    }

    private JsonObject buildResponseWithArr(List<BookCreature> list, String message){
        JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();

        for (BookCreature book : list) {
            JsonObject pointJson = buildResponseMessage("books", book);
            arrayBuilder.add(pointJson);
        }

        return Json.createObjectBuilder().add(message, arrayBuilder).build();
    }

    private JsonObject buildResponseWithImportArr(List<ImportHistory> list, String message){
        JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();

        for (ImportHistory importHistory : list) {
            JsonObject pointJson = buildResponseMessageWithImportHistory("imports", importHistory);
            arrayBuilder.add(pointJson);
        }

        return Json.createObjectBuilder().add(message, arrayBuilder).build();
    }

    private JsonObject buildResponseMessage(String message, BookCreature bookCreature) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("message", message);

        if (bookCreature != null) {
            JsonObjectBuilder creatureBuilder = Json.createObjectBuilder()
                    .add("id", bookCreature.getId() == null ? -1 : bookCreature.getId())
                    .add("name", bookCreature.getName())
                    .add("age", bookCreature.getAge())
                    .add("attackLevel", bookCreature.getAttackLevel())
                    .add("defenseLevel", bookCreature.getDefenseLevel());

            if (bookCreature.getCreationDate() != null) {
                creatureBuilder.add("creationDate", bookCreature.getCreationDate().toString());
            }

            if (bookCreature.getCreatureType() != null) {
                creatureBuilder.add("creatureType", bookCreature.getCreatureType().name());
            }

            if (bookCreature.getCoordinates() != null) {
                creatureBuilder.add("coordinates", Json.createObjectBuilder()
                        .add("x", bookCreature.getCoordinates().getX())
                        .add("y", bookCreature.getCoordinates().getY())
                );
            }

            if (bookCreature.getCreatureLocation() != null) {
                creatureBuilder.add("creatureLocation", Json.createObjectBuilder()
                        .add("id", bookCreature.getCreatureLocation().getId() == null ? -1 : bookCreature.getCreatureLocation().getId())
                        .add("name", bookCreature.getCreatureLocation().getName())
                        .add("area", bookCreature.getCreatureLocation().getArea())
                        .add("population", bookCreature.getCreatureLocation().getPopulation())
                        .add("establishmentDate", bookCreature.getCreatureLocation().getEstablishmentDate() == null ? "time" : bookCreature.getCreatureLocation().getEstablishmentDate().toString())
                        .add("governor", bookCreature.getCreatureLocation().getGovernor().toString())
                        .add("capital", bookCreature.getCreatureLocation().getCapital().toString())
                        .add("populationDensity", bookCreature.getCreatureLocation().getPopulationDensity())
                );
            } else {
                creatureBuilder.add("creatureLocation", Json.createObjectBuilder());
            }

            if (bookCreature.getRing() != null) {
                creatureBuilder.add("ring", Json.createObjectBuilder()
                        .add("id", bookCreature.getRing().getId() == null ? -1 : bookCreature.getRing().getId())
                        .add("name", bookCreature.getRing().getName())
                        .add("weight", bookCreature.getRing().getWeight())
                );
            } else {
                creatureBuilder.add("ring", Json.createObjectBuilder());
            }

            builder.add("bookCreature", creatureBuilder);
        }

        return builder.build();
    }

    private JsonObject buildResponseMessageWithImportHistory(String message, ImportHistory importHistory){
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("message", message);

        if (importHistory != null) {
            JsonObjectBuilder importBuilder = Json.createObjectBuilder()
                    .add("id", importHistory.getId() == null ? -1 : importHistory.getId())
                    .add("status", importHistory.getStatus().toString())
                    .add("addedBooksAmount",
                            importHistory.getAddedBooksAmount() == null ? 0 : importHistory.getAddedBooksAmount())
                    .add("fileKey",
                            importHistory.getFileKey() == null ? "" : importHistory.getFileKey());

            builder.add("import", importBuilder);
        }
        return builder.build();
    }
}
