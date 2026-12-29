package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Question;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Api(value = "/question", description = "Endpoint for submitting app questions (EJ2)")
@Path("/question")

public class QuestionService {

    private static List<Question> questions = new ArrayList<>();

    @POST
    @ApiOperation(value = "Submit a new question", notes = "Receives a question from the Android app")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Question.class),
            @ApiResponse(code = 400, message = "Bad Request - Missing required fields")
    })
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response postQuestion(Question question) {
        if (question == null || question.getTitle().isEmpty() || question.getMessage().isEmpty()) {
            return Response.status(400).entity("Title and message are required").build();
        }

        questions.add(question);
        return Response.status(201).entity(question).build();
    }

}
