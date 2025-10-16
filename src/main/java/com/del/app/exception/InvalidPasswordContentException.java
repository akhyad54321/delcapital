package com.del.app.exception;


import org.springframework.http.HttpStatus;

public class InvalidPasswordContentException extends HttpStatusException {
    public InvalidPasswordContentException(String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
