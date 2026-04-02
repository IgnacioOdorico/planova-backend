package com.Planova.Planova.controller;

import com.Planova.Planova.dto.ColumnaRequestDTO;
import com.Planova.Planova.dto.ColumnaResponseDTO;
import com.Planova.Planova.service.ColumnaService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class ColumnaController {

    private final ColumnaService columnaService;

    public ColumnaController(ColumnaService columnaService) {
        this.columnaService = columnaService;
    }

    // ➕ CREATE columna
    @PostMapping("/columnas")
    public ResponseEntity<ColumnaResponseDTO> crearColumna(
            @Valid @RequestBody ColumnaRequestDTO request) {

        return ResponseEntity.status(201).body(columnaService.crearColumna(request));
    }

    // 📄 GET columnas de un proyecto (con tareas)
    @GetMapping("/proyectos/{proyectoId}/columnas")
    public ResponseEntity<List<ColumnaResponseDTO>> obtenerColumnas(
            @PathVariable Long proyectoId) {

        return ResponseEntity.ok(columnaService.obtenerColumnasPorProyecto(proyectoId));
    }

    // ✏️ UPDATE columna (título u orden)
    @PutMapping("/columnas/{id}")
    public ResponseEntity<ColumnaResponseDTO> actualizarColumna(
            @PathVariable Long id,
            @Valid @RequestBody ColumnaRequestDTO request) {

        return ResponseEntity.ok(columnaService.actualizarColumna(id, request));
    }

    // ❌ DELETE columna (elimina tareas por cascade)
    @DeleteMapping("/columnas/{id}")
    public ResponseEntity<Void> eliminarColumna(@PathVariable Long id) {

        columnaService.eliminarColumna(id);
        return ResponseEntity.noContent().build();
    }
}