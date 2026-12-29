package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Media;
import edu.upc.dsa.domain.repository.MediaManager;
import edu.upc.dsa.domain.repository.MediaManagerImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Api(value = "/media", description = "Endpoint to Media Service")
@Path("/media")
public class MediaService {

    private MediaManager mm;

    public MediaService() {
        this.mm = MediaManagerImpl.getInstance();
    }

    @GET
    @ApiOperation(value = "get all videos", notes = "Retorna todos los videos")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Media.class, responseContainer = "List")
    })
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getVideos() {

        List<Media> videos = this.mm.findAllVideos();

        GenericEntity<List<Media>> entity = new GenericEntity<List<Media>>(videos) {};
        return Response.status(201).entity(entity).build();
    }
}