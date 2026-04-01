package com.Planova.Planova.controller;

import com.Planova.Planova.dto.TareaRequestDTO;
import com.Planova.Planova.dto.TareaResponseDTO;
import com.Planova.Planova.service.TareaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tareas")
public class TareaController {

    private final TareaService tareaService;

    public TareaController(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    // ➕ CREATE
    @PostMapping
    public ResponseEntity<TareaResponseDTO> crearTarea(@RequestBody TareaRequestDTO request) {
        return ResponseEntity.ok(tareaService.crearTarea(request));
    }

    // 🔍 GET por id
    @GetMapping("/{id}")
    public ResponseEntity<TareaResponseDTO> obtenerTarea(@PathVariable Long id) {
        return ResponseEntity.ok(tareaService.obtenerTarea(id));
    }

    // ✏️ UPDATE
    @PatchMapping("/{id}")
    public ResponseEntity<TareaResponseDTO> actualizarTarea(
            @PathVariable Long id,
            @RequestBody TareaRequestDTO request) {

        return ResponseEntity.ok(tareaService.actualizarTarea(id, request));
    }

    // ❌ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTarea(@PathVariable Long id) {
        tareaService.eliminarTarea(id);
        return ResponseEntity.noContent().build();
    }
}