package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Faq;
import io.swagger.annotations.*;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Api(value = "/faqs", description = "Endpoint to FAQ Service")
@Path("/faqs")
public class FaqService {
    @GET
    @ApiOperation(value = "get de las FAQs", notes = "Datos dummy")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Successful", response = Faq.class, responseContainer = "List")
    })
    @Produces(MediaType.APPLICATION_JSON)
    public Response getFaqs() {
        System.out.println("GET /faqs preguntas recibidas");

        List<Faq> lista = new ArrayList<Faq>();
        lista.add(new Faq("2026-11-14", "¿Cómo puedo pasar la pantalla 1?", "Debe coger la tarjeta que está en el aula amarilla y abrir la puerta de recepción", "pauli"));
        lista.add(new Faq("2026-12-17", "Como voy a la tienda?", "Tiene que ir al menú principal y apretar el boton de Tienda", "gerri"));
        lista.add(new Faq("2026-12-01", "¿Cómo puedo puedo matar al gran fantasma?", "Debe conseguir la mega ninterna caza fantasmas y apuntarle hasta que se le acabe la vida al fantasma", "Espinete"));


        GenericEntity<List<Faq>> entity = new GenericEntity<List<Faq>>(lista) {};
        return Response.status(200).entity(entity).build();
    }
}