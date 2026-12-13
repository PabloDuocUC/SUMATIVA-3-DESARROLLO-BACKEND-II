package com.petsalud.backendpetsalud.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;
import java.util.Map;

@RestControllerAdvice
public class ManejadorErrores {

    // 404 si el recurso no existe, 400 para el resto de validaciones de los servicios
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> errorNegocio(IllegalArgumentException e) {
        String mensaje = e.getMessage() == null ? "Solicitud invalida" : e.getMessage();
        HttpStatus status = mensaje.toLowerCase().contains("no encontrad") ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(Map.of("error", mensaje));
    }

    // fecha con formato distinto a ISO 8601
    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<Map<String, String>> fechaInvalida(DateTimeParseException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "Formato de fecha invalido, usar yyyy-MM-ddTHH:mm:ss"));
    }
}
