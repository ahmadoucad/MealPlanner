package fr.urn.mastersime.mealplanner.resource;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

// Corps de requête JSON mal formé : 400 au lieu d'une erreur 500
@Provider
public class JsonErrorMapper implements ExceptionMapper<ProcessingException> {

    @Override
    public Response toResponse(ProcessingException exception) {
        return ErrorMessage.response(Response.Status.BAD_REQUEST, "Invalid JSON body");
    }
}
