package com.example.oportunidades_service.controller;

import com.example.oportunidades_service.model.Oportunidad;
import com.example.oportunidades_service.repository.OportunidadRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/oportunidades")
public class OportunidadController {

    private final OportunidadRepository repo;

    public OportunidadController(OportunidadRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Oportunidad> listar() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Oportunidad> obtener(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Oportunidad crear(@Valid @RequestBody Oportunidad oportunidad) {
        oportunidad.setId(null); // fuerza INSERT
        return repo.save(oportunidad);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Oportunidad> actualizar(@PathVariable Long id,
                                                  @Valid @RequestBody Oportunidad datos) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        datos.setId(id);
        return ResponseEntity.ok(repo.save(datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}