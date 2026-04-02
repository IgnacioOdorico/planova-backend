package com.Planova.Planova.controller;

import com.Planova.Planova.dto.ProyectoRequestDTO;
import com.Planova.Planova.dto.ProyectoResponseDTO;
import com.Planova.Planova.service.ProyectoService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/proyectos")
public class ProyectoController {

    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    // 📄 GET mis proyectos
    @GetMapping
    public ResponseEntity<List<ProyectoResponseDTO>> obtenerMisProyectos() {
        return ResponseEntity.ok(proyectoService.obtenerMisProyectos());
    }

    // ➕ CREATE — 201 Created
    @PostMapping
    public ResponseEntity<ProyectoResponseDTO> crearProyecto(@Valid @RequestBody ProyectoRequestDTO request) {
        return ResponseEntity.status(201).body(proyectoService.crearProyecto(request));
    }

    // ✏️ UPDATE
    @PatchMapping("/{id}")
    public ResponseEntity<ProyectoResponseDTO> actualizarProyecto(
            @PathVariable Long id,
            @Valid @RequestBody ProyectoRequestDTO request) {

        return ResponseEntity.ok(proyectoService.actualizarProyecto(id, request));
    }

    // ❌ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProyecto(@PathVariable Long id) {
        proyectoService.eliminarProyecto(id);
        return ResponseEntity.noContent().build();
    }
}