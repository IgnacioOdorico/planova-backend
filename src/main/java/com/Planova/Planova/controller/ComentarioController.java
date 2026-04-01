package com.Planova.Planova.controller;

import com.Planova.Planova.dto.ComentarioRequestDTO;
import com.Planova.Planova.dto.ComentarioResponseDTO;
import com.Planova.Planova.service.ComentarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comentarios")
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    // 📄 GET por tarea
    @GetMapping("/tarea/{tareaId}")
    public ResponseEntity<List<ComentarioResponseDTO>> obtenerComentarios(
            @PathVariable Long tareaId) {

        return ResponseEntity.ok(
                comentarioService.obtenerComentariosPorTarea(tareaId)
        );
    }

    // ➕ CREATE
    @PostMapping
    public ResponseEntity<ComentarioResponseDTO> crearComentario(
            @RequestBody ComentarioRequestDTO request) {

        return ResponseEntity.ok(
                comentarioService.crearComentario(request)
        );
    }

    // ✏️ UPDATE
    @PatchMapping("/{id}")
    public ResponseEntity<ComentarioResponseDTO> actualizarComentario(
            @PathVariable Long id,
            @RequestParam String contenido) {

        return ResponseEntity.ok(
                comentarioService.actualizarComentario(id, contenido)
        );
    }

    // ❌ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarComentario(@PathVariable Long id) {

        comentarioService.eliminarComentario(id);
        return ResponseEntity.noContent().build();
    }
}