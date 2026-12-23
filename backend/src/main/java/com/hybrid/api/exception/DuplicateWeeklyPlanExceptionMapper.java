package com.hybrid.api.exception;

import com.hybrid.application.exception.DuplicateWeeklyPlanException;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class DuplicateWeeklyPlanExceptionMapper implements ExceptionMapper<DuplicateWeeklyPlanException> {

    @Override
    public Response toResponse(DuplicateWeeklyPlanException exception) {
        return Response.status(Response.Status.CONFLICT).build();
    }
}
