package com.epam.rd.autocode.assessment.appliances.config;


import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleMethodArgumentNotValidException(MethodArgumentNotValidException e, Model model) {
        Map<String, String> errorMap = new HashMap<>();

        e.getAllErrors().forEach(err -> {
            String fieldName = ((FieldError) err).getField();
            String message = err.getDefaultMessage();
            errorMap.put(fieldName, message);
        });

        model.addAttribute("message", "No allowed");

        return "error";
    }

    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public String handleDaoException(org.springframework.dao.DataAccessException ex,
                                     Model model) {

        log.error("Database error: {}", ex.getMessage());

        model.addAttribute(
                "message",
                "Database operation failed. Please try again."
        );

        return "error";
    }
}
