package com.forohub.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 - Recurso no encontrado
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail handleNotFound(RecursoNoEncontradoException ex,
                                        HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Recurso no encontrado");
        pd.setType(URI.create("https://forohub.com/errors/not-found"));
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("path", request.getRequestURI());
        return pd;
    }

    // 409 - Conflicto (duplicado)
    @ExceptionHandler({TopicoYaExisteException.class, EmailYaRegistradoException.class})
    public ProblemDetail handleConflict(RuntimeException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Conflicto");
        pd.setType(URI.create("https://forohub.com/errors/conflict"));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    // 403 - Sin permisos
    @ExceptionHandler({AccesoDenegadoException.class, AccessDeniedException.class})
    public ProblemDetail handleForbidden(RuntimeException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        pd.setTitle("Acceso denegado");
        pd.setType(URI.create("https://forohub.com/errors/forbidden"));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    // 400 - Validación de campos (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errores = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Inválido"
                ));

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Errores de validación en los campos");
        pd.setTitle("Datos inválidos");
        pd.setType(URI.create("https://forohub.com/errors/validation"));
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("errores", errores);
        return pd;
    }

    // 500 - Error genérico
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
        pd.setTitle("Error interno");
        pd.setType(URI.create("https://forohub.com/errors/internal"));
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("error", ex.getMessage());
        return pd;
    }
}
