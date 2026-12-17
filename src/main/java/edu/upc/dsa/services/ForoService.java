package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.ForoMensaje;
import edu.upc.dsa.util.ForoDAO;
import edu.upc.dsa.util.UserDAO;
import io.swagger.annotations.*;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.SQLException;
import java.util.List;

@Api(value = "/foro", description = "Endpoint to Foro Service")
@Path("/foro")
public class ForoService {

    @GET
    @ApiOperation(value = "get foro messages", notes = "Últimos 50 mensajes, el más nuevo primero")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Successful", response = ForoMensaje.class, responseContainer = "List")
    })
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMensajes() {
        try {
            List<ForoMensaje> lista = ForoDAO.ultimos(50);
            GenericEntity<List<ForoMensaje>> entity = new GenericEntity<List<ForoMensaje>>(lista) {};
            return Response.status(200).entity(entity).build();
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
    }

    @POST
    @ApiOperation(value = "post a message", notes = "Publica un mensaje en el foro")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Creado"),
            @ApiResponse(code = 400, message = "Mensaje vacío o demasiado largo"),
            @ApiResponse(code = 404, message = "Usuario no existe")
    })
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addMensaje(ForoMensaje m) {
        if (m == null || m.getUsername() == null || m.getTexto() == null)
            return Response.status(400).build();

        String texto = m.getTexto().trim();

        if (texto.isEmpty() || texto.length() > 500)
            return Response.status(400).build();
        try
        {
            if (UserDAO.find(m.getUsername(), null) == null)
                return Response.status(404).build();

            ForoDAO.insert(m.getUsername(), texto);
            return Response.status(201).build();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return Response.status(500).build();
        }
    }
}