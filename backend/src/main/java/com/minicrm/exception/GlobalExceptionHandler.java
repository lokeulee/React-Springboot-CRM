package com.minicrm.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.minicrm.contact.exception.ContactNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ContactNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleContactNotFound(
        ContactNotFoundException ex
    ) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Contact not found",
                ex.getMessage(),
                null
            ));

            
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
        MethodArgumentNotValidException ex
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        // achieves the same result as the forEach loop below
        // for (FieldError error : ex.getBindingResult().getFieldErrors()) {
        //     fieldErrors.put(
        //         error.getField(),
        //         error.getDefaultMessage()
        //     );
        // }

        ex.getBindingResult()
            .getFieldErrors()
            .forEach(error -> {
                fieldErrors.put(
                    error.getField(),
                    error.getDefaultMessage()
                );
            });

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed",
                "Please check your input",
                fieldErrors
            ));
    }
}