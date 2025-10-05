package API;

import model.BookCreature;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/book")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookCreatureResource {

    @GET
    @Path("/data")
    public Response data(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        return Response.status(Response.Status.OK).entity(bookCreature).build();
    }

    @POST
    @Path("/create")
    public Response create(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        return Response.status(Response.Status.CREATED).entity(bookCreature).build();
    }

    @POST
    @Path("/modify")
    public Response modify(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        return Response.status(Response.Status.OK).entity(bookCreature).build();
    }

    @DELETE
    @Path("/delete")
    public Response delete(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        return Response.status(Response.Status.OK).entity(bookCreature).build();
    }

    @GET
    @Path("/rings")
    public Response rings(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        return Response.status(Response.Status.OK).entity(bookCreature).build();
    }

    @GET
    @Path("/names")
    public Response names(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        return Response.status(Response.Status.OK).entity(bookCreature).build();
    }

    @GET
    @Path("/attackLevels")
    public Response attackLevels(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        return Response.status(Response.Status.OK).entity(bookCreature).build();
    }

    @POST
    @Path("/rings_exchange")
    public Response ringsExchange(@NotNull(message = "Body is null") @Valid BookCreature bookCreature) {
        return Response.status(Response.Status.OK).entity(bookCreature).build();
    }

    @DELETE
    @Path("/cities_destroy")
    public Response citiesDestroy() {
        return Response.status(Response.Status.OK).build();
    }
}
