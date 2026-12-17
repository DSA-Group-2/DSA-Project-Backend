package edu.upc.dsa.services;


import edu.upc.dsa.domain.models.Insignia;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


@Api(value = "/user", description = "Endpoint to Insignia Service")
@Path("/user/{username}/badges")

public class InsigniaService {

    private static final String KERMIT = "https://cdn.pixabay.com/photo/2017/07/11/15/51/kermit-2493979_1280.png";

    private HashMap<String, List<Insignia>> insignias;

    public InsigniaService()
    {
        this.insignias = new HashMap<>();

        List<Insignia> manolo = new ArrayList<>();
        manolo.add(new Insignia("dsacourse", KERMIT));
        manolo.add(new Insignia("eacourse", KERMIT));
        this.insignias.put("Manolo", manolo);

        List<Insignia> chaval = new ArrayList<>();
        chaval.add(new Insignia("socourse", KERMIT));
        this.insignias.put("ElChavalPeca", chaval);
    }

    @GET
    @ApiOperation(value = "get insignias of a User", notes = "Insignias (nombre, imagen) de un usuario")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Insignia.class, responseContainer = "List")
    })
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getInsignias(@PathParam("username") String username) {
        System.out.println("GET /user/" + username + "/badges");

        List<Insignia> lista = this.insignias.get(username);
        if (lista == null) {
            // Insignia por defecto si no tienes otra
            lista = new ArrayList<>();
            lista.add(new Insignia("dsacourse", KERMIT));
        }

        GenericEntity<List<Insignia>> entity = new GenericEntity<List<Insignia>>(lista) {};
        return Response.status(201).entity(entity).build();
    }

}