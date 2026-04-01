package com.Planova.Planova.controller;

import com.Planova.Planova.dto.ProyectoRequestDTO;
import com.Planova.Planova.dto.ProyectoResponseDTO;
import com.Planova.Planova.dto.TareaResponseDTO;
import com.Planova.Planova.service.ProyectoService;
import com.Planova.Planova.service.TareaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/proyectos")
public class ProyectoController {

    private final ProyectoService proyectoService;
    private final TareaService tareaService;

    public ProyectoController(ProyectoService proyectoService,
                              TareaService tareaService) {
        this.proyectoService = proyectoService;
        this.tareaService = tareaService;
    }

    // 📄 GET mis proyectos
    @GetMapping
    public ResponseEntity<List<ProyectoResponseDTO>> obtenerMisProyectos() {
        return ResponseEntity.ok(proyectoService.obtenerMisProyectos());
    }

    // ➕ CREATE
    @PostMapping
    public ResponseEntity<ProyectoResponseDTO> crearProyecto(@RequestBody ProyectoRequestDTO request) {
        return ResponseEntity.ok(proyectoService.crearProyecto(request));
    }

    // ✏️ UPDATE
    @PatchMapping("/{id}")
    public ResponseEntity<ProyectoResponseDTO> actualizarProyecto(
            @PathVariable Long id,
            @RequestBody ProyectoRequestDTO request) {

        return ResponseEntity.ok(proyectoService.actualizarProyecto(id, request));
    }

    // ❌ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProyecto(@PathVariable Long id) {
        proyectoService.eliminarProyecto(id);
        return ResponseEntity.noContent().build();
    }

    // 📌 tareas del proyecto (ya seguro por diseño)
    @GetMapping("/{id}/tareas")
    public ResponseEntity<List<TareaResponseDTO>> obtenerTareas(@PathVariable Long id) {
        return ResponseEntity.ok(tareaService.obtenerTareasPorProyecto(id));
    }
}