package API;

import model.BookCreature;
import model.MagicCity;
import model.Ring;
import services.BookCreatureService;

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
import java.util.List;

@Path("/book")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookCreatureResource {

    @Inject
    BookCreatureService bookCreatureService;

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
        var res = bookCreatureService.creation(bookCreature);
        if (res){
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
        var res = bookCreatureService.deleteBook(bookCreature);
        if (res){
            return Response.status(Response.Status.OK)
                    .entity(buildResponseMessage("Successful deleting", null))
                    .build();
        } else {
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

    private JsonObject buildResponseWithArr(List<BookCreature> list, String message){
        JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();

        for (BookCreature book : list) {
            JsonObject pointJson = buildResponseMessage("books", book);
            arrayBuilder.add(pointJson);
        }

        return Json.createObjectBuilder().add(message, arrayBuilder).build();
    }

    private JsonObject buildResponseMessage(String message, BookCreature bookCreature) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("message", message);

        if (bookCreature != null) {
            JsonObjectBuilder creatureBuilder = Json.createObjectBuilder()
                    .add("id", bookCreature.getId())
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
                        .add("id", bookCreature.getCreatureLocation().getId())
                        .add("name", bookCreature.getCreatureLocation().getName())
                        .add("area", bookCreature.getCreatureLocation().getArea())
                        .add("population", bookCreature.getCreatureLocation().getPopulation())
                        .add("establishmentDate", bookCreature.getCreatureLocation().getEstablishmentDate().toString())
                        .add("governor", bookCreature.getCreatureLocation().getGovernor().toString())
                        .add("capital", bookCreature.getCreatureLocation().getCapital().toString())
                        .add("populationDensity", bookCreature.getCreatureLocation().getPopulationDensity())
                );
            } else {
                creatureBuilder.add("creatureLocation", Json.createObjectBuilder());
            }

            if (bookCreature.getRing() != null) {
                creatureBuilder.add("ring", Json.createObjectBuilder()
                        .add("id", bookCreature.getRing().getId())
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
}
