package com.ilicitan_airlines.backend.global.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integrityViolation() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "La operación entra en conflicto con los datos actuales");
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ProblemDetail concurrentOperation() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Otra operación está modificando estos datos. Inténtalo de nuevo");
    }

    @ExceptionHandler(IlicitanAirlinesException.class)
    public ProblemDetail invalidData(IlicitanAirlinesException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
}
