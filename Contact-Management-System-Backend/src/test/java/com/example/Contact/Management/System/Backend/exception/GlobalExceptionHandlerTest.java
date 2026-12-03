package com.example.Contact.Management.System.Backend.exception;


import com.example.Contact.Management.System.Backend.exceptions.DuplicateResourceException;
import com.example.Contact.Management.System.Backend.exceptions.ErrorResponse;
import com.example.Contact.Management.System.Backend.exceptions.GlobalExceptionHandler;
import com.example.Contact.Management.System.Backend.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.context.request.ServletWebRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFoundReturns404() {
        ResponseEntity<ErrorResponse> response =
                handler.handleNotFound(new ResourceNotFoundException("Contact not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Contact not found", response.getBody().message());
    }

    @Test
    void duplicateReturns409() {
        ResponseEntity<ErrorResponse> response =
                handler.handleDuplicate(new DuplicateResourceException("Email already registered"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().status());
    }

    @Test
    void unexpectedErrorHidesDetails() {
        ResponseEntity<ErrorResponse> response =
                handler.handleUnexpected(new IllegalStateException("secret internal detail"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred", response.getBody().message());
    }
    @Test
    void springMvcExceptionKeepsItsStatus() throws Exception {
        var ex = new HttpRequestMethodNotSupportedException("POST");
        var request = new ServletWebRequest(
                new MockHttpServletRequest());
        ResponseEntity<Object> response = handler.handleException(ex, request);
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertEquals(405, ((ErrorResponse) response.getBody()).status());
    }
}