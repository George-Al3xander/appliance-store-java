package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@ControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e,
            Model model,
            Locale locale) {

        Map<String, String> errorMap = new HashMap<>();

        e.getAllErrors().forEach(err -> {
            String fieldName = ((FieldError) err).getField();
            String message = err.getDefaultMessage();
            errorMap.put(fieldName, message);
        });

        model.addAttribute(
                "message",
                messageSource.getMessage("error.notAllowed", null, locale)
        );

        return "error";
    }

    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public String handleDaoException(
            org.springframework.dao.DataAccessException ex,
            Model model,
            Locale locale) {

        log.error("Database error: {}", ex.getMessage());

        model.addAttribute(
                "message",
                messageSource.getMessage("error.databaseFailed", null, locale)
        );

        return "error";
    }

    @ExceptionHandler(EntityNotFound.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleEntityNotFound(
            EntityNotFound ex,
            Model model,
            Locale locale) {

        String message = messageSource.getMessage(
                "error.entityNotFound",
                new Object[]{ex.getEntityName()},
                locale
        );

        model.addAttribute("message", message);

        return "error";
    }
}