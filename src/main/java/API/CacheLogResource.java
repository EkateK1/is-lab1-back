package API;

import utils.CacheLogConfig;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/cache")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CacheLogResource {

    @Inject
    private CacheLogConfig cacheLogConfig;

    @GET
    @Path("/get_status")
    public Response getCacheLogStatus() {
        return Response.ok(cacheLogConfig.isEnabled()).build();
    }

    @GET
    @Path("/reset_status")
    public Response resetCacheLogStatus() {
        cacheLogConfig.setEnabled(!cacheLogConfig.isEnabled());
        return Response.ok(cacheLogConfig.isEnabled()).build();
    }
}
