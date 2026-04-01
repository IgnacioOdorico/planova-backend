package com.Planova.Planova.service;

import com.Planova.Planova.dto.ProyectoRequestDTO;
import com.Planova.Planova.dto.ProyectoResponseDTO;
import com.Planova.Planova.exception.ApiException;
import com.Planova.Planova.model.Proyecto;
import com.Planova.Planova.model.Usuario;
import com.Planova.Planova.repository.ProyectoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProyectoService {

    private final ProyectoRepository proyectoRepository;

    public ProyectoService(ProyectoRepository proyectoRepository) {
        this.proyectoRepository = proyectoRepository;
    }

    // 🔐 usuario logueado
    private Usuario getUsuarioLogueado() {
        return (Usuario) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
    }

    // 🔁 mapper
    private ProyectoResponseDTO mapToDTO(Proyecto p) {
        return ProyectoResponseDTO.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .usuarioId(p.getUsuario().getId())
                .build();
    }

    // 📄 GET mis proyectos
    public List<ProyectoResponseDTO> obtenerMisProyectos() {

        Usuario usuario = getUsuarioLogueado();

        return proyectoRepository.findByUsuario(usuario)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // 🔍 GET proyecto por id (seguro)
    public Proyecto obtenerProyectoPorId(Long id) {

        Usuario usuario = getUsuarioLogueado();

        return proyectoRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Proyecto no encontrado"));
    }

    // ➕ CREATE
    public ProyectoResponseDTO crearProyecto(ProyectoRequestDTO request) {

        Usuario usuario = getUsuarioLogueado();

        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Nombre requerido");
        }

        Proyecto proyecto = Proyecto.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .fechaCreacion(LocalDateTime.now())
                .usuario(usuario)
                .build();

        return mapToDTO(proyectoRepository.save(proyecto));
    }

    // ✏️ UPDATE
    public ProyectoResponseDTO actualizarProyecto(Long id, ProyectoRequestDTO request) {

        Proyecto proyecto = obtenerProyectoPorId(id);

        if (request.getNombre() != null) {
            proyecto.setNombre(request.getNombre());
        }

        if (request.getDescripcion() != null) {
            proyecto.setDescripcion(request.getDescripcion());
        }

        return mapToDTO(proyectoRepository.save(proyecto));
    }

    // ❌ DELETE
    public void eliminarProyecto(Long id) {

        Proyecto proyecto = obtenerProyectoPorId(id);
        proyectoRepository.delete(proyecto);
    }
}