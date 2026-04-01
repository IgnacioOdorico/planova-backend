package com.Planova.Planova.service;

import com.Planova.Planova.dto.*;
import com.Planova.Planova.exception.ApiException;
import com.Planova.Planova.model.Rol;
import com.Planova.Planova.model.Usuario;
import com.Planova.Planova.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 🔐 usuario logueado
    private Usuario obtenerUsuarioLogueado() {
        return (Usuario) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
    }

    // 🔁 mapper
    private UsuarioResponseDTO mapToDTO(Usuario u) {
        return UsuarioResponseDTO.builder()
                .id(u.getId())
                .nombre(u.getNombre())
                .email(u.getEmail())
                .build();
    }

    // 👤 GET /usuarios/me
    public UsuarioResponseDTO obtenerMiUsuario() {
        return mapToDTO(obtenerUsuarioLogueado());
    }

    // 👑 GET /usuarios (ADMIN)
    public List<UsuarioResponseDTO> obtenerUsuarios() {

        Usuario usuario = obtenerUsuarioLogueado();

        if (usuario.getRol() != Rol.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No autorizado");
        }

        return usuarioRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ✏️ PATCH nombre
    public void actualizarMiUsuario(UpdateUsuarioDTO request) {

        Usuario usuario = obtenerUsuarioLogueado();

        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Nombre inválido");
        }

        usuario.setNombre(request.getNombre());
        usuarioRepository.save(usuario);
    }

    // 🔒 PATCH password
    public void cambiarPassword(ChangePasswordDTO request) {

        Usuario usuario = obtenerUsuarioLogueado();

        if (!passwordEncoder.matches(request.getOldPassword(), usuario.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Contraseña incorrecta");
        }

        usuario.setPassword(passwordEncoder.encode(request.getNewPassword()));
        usuarioRepository.save(usuario);
    }
}