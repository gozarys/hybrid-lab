package com.hybrid.api.exception;

import com.hybrid.application.exception.DuplicateEmailException;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class DuplicateEmailExceptionMapper implements ExceptionMapper<DuplicateEmailException> {

    @Override
    public Response toResponse(DuplicateEmailException exception) {
        return Response.status(Response.Status.CONFLICT).build();
    }
}
