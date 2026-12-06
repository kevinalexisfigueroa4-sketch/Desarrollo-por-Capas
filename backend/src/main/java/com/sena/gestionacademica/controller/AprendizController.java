package com.sena.gestionacademica.controller;

import com.sena.gestionacademica.model.Aprendiz;
import com.sena.gestionacademica.repository.AprendizRepository;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/aprendices")
public class AprendizController {

    private final AprendizRepository repo;

    public AprendizController(AprendizRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Aprendiz> obtenerTodos() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Aprendiz obtenerPorId(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontro un aprendiz con el id " + id));
    }

    @GetMapping("/buscar")
    public List<Aprendiz> buscarAprendices(@RequestParam(name = "texto", defaultValue = "") String texto) {
        String criterio = texto.trim();
        return criterio.isEmpty() ? repo.findAll() : repo.buscarPorTexto(criterio);
    }

    @PostMapping
    public ResponseEntity<Aprendiz> registrar(@Valid @RequestBody Aprendiz nuevo) {
        if (repo.existsByDocumento(nuevo.getDocumento())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Ya existe un aprendiz con el documento " + nuevo.getDocumento());
        }
        if (repo.existsByCorreo(nuevo.getCorreo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Ya existe un aprendiz con el correo " + nuevo.getCorreo());
        }
        nuevo.setId(null);
        Aprendiz creado = repo.save(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public Aprendiz modificar(@PathVariable Long id, @Valid @RequestBody Aprendiz cambios) {
        Aprendiz actual = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontro un aprendiz con el id " + id));

        repo.findByDocumento(cambios.getDocumento()).ifPresent(otro -> {
            if (!otro.getId().equals(id)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "El documento " + cambios.getDocumento() + " ya esta registrado");
            }
        });

        repo.findByCorreo(cambios.getCorreo()).ifPresent(otro -> {
            if (!otro.getId().equals(id)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "El correo " + cambios.getCorreo() + " ya esta registrado");
            }
        });

        actual.setDocumento(cambios.getDocumento());
        actual.setNombres(cambios.getNombres());
        actual.setApellidos(cambios.getApellidos());
        actual.setCorreo(cambios.getCorreo());
        actual.setTelefono(cambios.getTelefono());
        actual.setFechaNacimiento(cambios.getFechaNacimiento());
        actual.setCiudad(cambios.getCiudad());
        actual.setEstado(cambios.getEstado());
        return repo.save(actual);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> borrar(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No se encontro un aprendiz con el id " + id);
        }
        repo.deleteById(id);
        return Map.of("mensaje", "Aprendiz eliminado correctamente", "id", id);
    }
}
