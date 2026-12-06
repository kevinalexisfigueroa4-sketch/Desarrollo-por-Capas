package com.sena.gestionacademica.controller;

import com.sena.gestionacademica.model.Programa;
import com.sena.gestionacademica.repository.ProgramaRepository;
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
@RequestMapping("/api/programas")
public class ProgramaController {

    private final ProgramaRepository repo;

    public ProgramaController(ProgramaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Programa> obtenerTodos() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Programa obtenerPorId(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe un programa con el id " + id));
    }

    @GetMapping("/buscar")
    public List<Programa> filtrarProgramas(@RequestParam(name = "texto", defaultValue = "") String texto) {
        String filtro = texto.trim();
        return filtro.isEmpty() ? repo.findAll() : repo.buscarPorTexto(filtro);
    }

    @PostMapping
    public ResponseEntity<Programa> registrar(@Valid @RequestBody Programa datos) {
        if (repo.existsByCodigo(datos.getCodigo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Ya existe un programa con el codigo " + datos.getCodigo());
        }
        datos.setId(null);
        Programa guardado = repo.save(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public Programa modificar(@PathVariable Long id, @Valid @RequestBody Programa cambios) {
        Programa actual = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe un programa con el id " + id));

        repo.findByCodigo(cambios.getCodigo()).ifPresent(encontrado -> {
            if (!encontrado.getId().equals(id)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "El codigo " + cambios.getCodigo() + " ya pertenece a otro programa");
            }
        });

        actual.setNombre(cambios.getNombre());
        actual.setCodigo(cambios.getCodigo());
        actual.setNivel(cambios.getNivel());
        actual.setDuracion(cambios.getDuracion());
        actual.setEstado(cambios.getEstado());
        return repo.save(actual);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> borrar(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No existe un programa con el id " + id);
        }
        repo.deleteById(id);
        return Map.of("mensaje", "Programa eliminado correctamente", "id", id);
    }
}
