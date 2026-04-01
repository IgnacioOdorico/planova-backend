package com.Planova.Planova.dto;

import lombok.Data;

@Data
public class ProyectoRequestDTO {

    private String nombre;
    private String descripcion;

    // usuario dueño del proyecto
    private Long usuarioId;
}