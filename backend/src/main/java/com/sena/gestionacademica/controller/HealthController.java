package com.sena.gestionacademica.controller;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> verificarEstado() {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("status", "UP");
        respuesta.put("service", "gestion-academica-api");
        respuesta.put("message", "Servidor Spring Boot activo y operando correctamente");
        respuesta.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(respuesta);
    }
}
