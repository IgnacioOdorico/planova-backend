package com.Planova.Planova.service;

import com.Planova.Planova.dto.ComentarioRequestDTO;
import com.Planova.Planova.dto.ComentarioResponseDTO;
import com.Planova.Planova.exception.ApiException;
import com.Planova.Planova.model.*;
import com.Planova.Planova.repository.ComentarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final TareaService tareaService;

    public ComentarioService(ComentarioRepository comentarioRepository,
                             TareaService tareaService) {
        this.comentarioRepository = comentarioRepository;
        this.tareaService = tareaService;
    }

    // 🔐 usuario logueado
    private Usuario getUsuarioLogueado() {
        return (Usuario) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
    }

    // 🔁 mapper
    private ComentarioResponseDTO mapToDTO(Comentario c) {
        return ComentarioResponseDTO.builder()
                .id(c.getId())
                .contenido(c.getContenido())
                .fechaCreacion(c.getFecha())
                .usuarioId(c.getUsuario().getId())
                .tareaId(c.getTarea().getId())
                .build();
    }

    // 📄 GET comentarios de una tarea
    public List<ComentarioResponseDTO> obtenerComentariosPorTarea(Long tareaId) {

        Tarea tarea = tareaService.obtenerTareaEntity(tareaId);
        // 🔥 ya valida ownership

        return comentarioRepository.findByTarea(tarea)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ➕ CREATE
    public ComentarioResponseDTO crearComentario(ComentarioRequestDTO request) {

        Usuario usuario = getUsuarioLogueado();

        Tarea tarea = tareaService.obtenerTareaEntity(request.getTareaId());

        if (request.getContenido() == null || request.getContenido().isBlank()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Contenido requerido");
        }

        Comentario comentario = Comentario.builder()
                .contenido(request.getContenido())
                .fecha(LocalDateTime.now())
                .usuario(usuario) // 🔥 CORRECTO
                .tarea(tarea)
                .build();

        return mapToDTO(comentarioRepository.save(comentario));
    }

    // ❌ DELETE
    public void eliminarComentario(Long id) {

        Comentario comentario = obtenerComentarioEntity(id);

        comentarioRepository.delete(comentario);
    }

    // ✏️ UPDATE
    public ComentarioResponseDTO actualizarComentario(Long id, String contenido) {

        Comentario comentario = obtenerComentarioEntity(id);

        if (contenido == null || contenido.isBlank()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Contenido inválido");
        }

        comentario.setContenido(contenido);

        return mapToDTO(comentarioRepository.save(comentario));
    }

    // 🔒 VALIDACIÓN COMPLETA
    private Comentario obtenerComentarioEntity(Long id) {

        Usuario usuario = getUsuarioLogueado();

        return comentarioRepository.findAll()
                .stream()
                .filter(c -> c.getId().equals(id))
                .filter(c -> c.getTarea().getProyecto().getUsuario().getId().equals(usuario.getId()))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Comentario no encontrado"));
    }
}