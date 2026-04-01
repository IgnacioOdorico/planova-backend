package com.Planova.Planova.service;

import com.Planova.Planova.dto.TareaRequestDTO;
import com.Planova.Planova.dto.TareaResponseDTO;
import com.Planova.Planova.exception.ApiException;
import com.Planova.Planova.model.*;
import com.Planova.Planova.repository.TareaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TareaService {

    private final TareaRepository tareaRepository;
    private final ProyectoService proyectoService;

    public TareaService(TareaRepository tareaRepository,
                        ProyectoService proyectoService) {
        this.tareaRepository = tareaRepository;
        this.proyectoService = proyectoService;
    }

    // 🔐 usuario logueado
    private Usuario getUsuarioLogueado() {
        return (Usuario) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
    }

    // 🔁 mapper
    private TareaResponseDTO mapToDTO(Tarea t) {
        return TareaResponseDTO.builder()
                .id(t.getId())
                .titulo(t.getTitulo())
                .descripcion(t.getDescripcion())
                .estado(t.getEstado())
                .prioridad(t.getPrioridad())
                .proyectoId(t.getProyecto().getId())
                .build();
    }

    // ➕ CREATE
    public TareaResponseDTO crearTarea(TareaRequestDTO request) {

        Proyecto proyecto = proyectoService.obtenerProyectoPorId(request.getProyectoId());
        // 🔥 esto ya valida que el proyecto sea del usuario

        if (request.getTitulo() == null || request.getTitulo().isBlank()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Título requerido");
        }

        Tarea tarea = Tarea.builder()
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .estado(request.getEstado())
                .prioridad(request.getPrioridad())
                .fechaCreacion(LocalDateTime.now())
                .fechaVencimiento(request.getFechaVencimiento())
                .proyecto(proyecto)
                .build();

        return mapToDTO(tareaRepository.save(tarea));
    }

    // ❌ DELETE
    public void eliminarTarea(Long id) {

        Tarea tarea = obtenerTareaPorId(id);
        tareaRepository.delete(tarea);
    }

    // 🔍 GET por ID (clave para comentarios)
    public TareaResponseDTO obtenerTarea(Long id) {
        return mapToDTO(obtenerTareaPorId(id));
    }

    private Tarea obtenerTareaPorId(Long id) {

        Usuario usuario = getUsuarioLogueado();

        return tareaRepository.findAll()
                .stream()
                .filter(t -> t.getId().equals(id))
                .filter(t -> t.getProyecto().getUsuario().getId().equals(usuario.getId()))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tarea no encontrada"));
    }

    // ✏️ UPDATE
    public TareaResponseDTO actualizarTarea(Long id, TareaRequestDTO request) {

        Tarea tarea = obtenerTareaPorId(id);

        if (request.getTitulo() != null) {
            tarea.setTitulo(request.getTitulo());
        }

        if (request.getDescripcion() != null) {
            tarea.setDescripcion(request.getDescripcion());
        }

        if (request.getEstado() != null) {
            tarea.setEstado(request.getEstado());
        }

        if (request.getPrioridad() != null) {
            tarea.setPrioridad(request.getPrioridad());
        }

        return mapToDTO(tareaRepository.save(tarea));
    }

    // 📄 GET tareas de proyecto
    public List<TareaResponseDTO> obtenerTareasPorProyecto(Long proyectoId) {

        Proyecto proyecto = proyectoService.obtenerProyectoPorId(proyectoId);

        actualizarTareasVencidas(proyecto);

        return tareaRepository.findByProyecto(proyecto)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ⚠️ mejora: solo tareas de ese proyecto
    private void actualizarTareasVencidas(Proyecto proyecto) {

        List<Tarea> tareas = tareaRepository.findByProyecto(proyecto);

        for (Tarea tarea : tareas) {

            if (tarea.getFechaVencimiento() != null &&
                    LocalDateTime.now().isAfter(tarea.getFechaVencimiento()) &&
                    tarea.getEstado() != Estado.completada) {

                tarea.setEstado(Estado.vencida);
                tareaRepository.save(tarea);
            }
        }
    }

    public Tarea obtenerTareaEntity(Long id) {
        return obtenerTareaPorId(id); // el privado que ya hicimos
    }
}