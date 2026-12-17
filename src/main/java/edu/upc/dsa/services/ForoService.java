package edu.upc.dsa.services;


import edu.upc.dsa.domain.models.Product;
import edu.upc.dsa.domain.models.Order;
import edu.upc.dsa.domain.models.User;
import edu.upc.dsa.util.ProductDAO;
import edu.upc.dsa.domain.models.Foro;


import edu.upc.dsa.domain.repository.Products.ProductManager;
import edu.upc.dsa.domain.repository.Products.ProductManagerImpl;


import edu.upc.dsa.exceptions.EmptyQueueException;
import edu.upc.dsa.exceptions.UserNotFoundException;
import edu.upc.dsa.util.DBUtils;
import edu.upc.dsa.util.RandomUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;


@Api(value = "/forum", description = "Endpoint to Foro Service")
@Path("/forum")

public class ForoService {

    @GET
    @ApiOperation(value = "get messages", notes = "Retorna todos los mensajes del foro")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Foro.class, responseContainer="List"),
    })
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)

    public Response getMessages() {

        List<Foro> messages = new ArrayList<>();

        messages.add(new Foro("He conseguido matar a cinco fantasmas en una sola partida.",
                "ElChavalPeca", "17/12/2026"));

        messages.add(new Foro("Hoy he conseguido completar el primer nivel.",
                "Espinete34", "17/12/2026"));

        messages.add(new Foro("Recomiendo comprar la linterna en la tienda.",
                "Manolo", "17/12/2026"));

        messages.add(new Foro("He conseguido subir varios puestos en el ranking.",
                "Toni", "17/12/2026"));

        GenericEntity<List<Foro>> entity = new GenericEntity<List<Foro>>(messages) {
        };

        return Response.status(200).entity(entity).build();
    }
}
