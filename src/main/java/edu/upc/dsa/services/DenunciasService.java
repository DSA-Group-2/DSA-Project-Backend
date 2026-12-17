package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Denuncia;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Path("/issue")
public class DenunciasService {

    private static List<Denuncia> denuncias = new ArrayList<>();

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response denunciar(Denuncia denuncia) {
        denuncias.add(denuncia);
        return Response.status(201).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDenuncias() {
        GenericEntity<List<Denuncia>> entity = new GenericEntity<List<Denuncia>>(denuncias) {};
        return Response.status(200).entity(entity).build();
    }
}