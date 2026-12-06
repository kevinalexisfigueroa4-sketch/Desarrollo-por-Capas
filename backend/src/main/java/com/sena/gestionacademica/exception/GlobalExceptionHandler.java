package com.sena.gestionacademica.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarEstadoHttp(ResponseStatusException ex) {
        int codigo = ex.getStatusCode().value();
        String mensaje = ex.getReason() != null ? ex.getReason() : "Error en la solicitud";
        return ResponseEntity.status(codigo).body(armarError(codigo, mensaje, null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            campos.put(err.getField(), err.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(armarError(HttpStatus.BAD_REQUEST.value(), "Hay campos invalidos en la peticion", campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(armarError(HttpStatus.BAD_REQUEST.value(),
                        "El cuerpo JSON tiene un formato invalido o un tipo de dato incorrecto", null));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> manejarIntegridadDatos(DataIntegrityViolationException ex) {
        return ResponseEntity.badRequest()
                .body(armarError(HttpStatus.BAD_REQUEST.value(),
                        "Violacion de integridad de datos: verifique campos unicos u obligatorios", null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarErrorInterno(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(armarError(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Ocurrio un error interno en el servidor", null));
    }

    private Map<String, Object> armarError(int status, String mensaje, Map<String, String> detalles) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("timestamp", Instant.now().toString());
        cuerpo.put("status", status);
        cuerpo.put("error", mensaje);
        if (detalles != null && !detalles.isEmpty()) {
            cuerpo.put("detalles", detalles);
        }
        return cuerpo;
    }
}
