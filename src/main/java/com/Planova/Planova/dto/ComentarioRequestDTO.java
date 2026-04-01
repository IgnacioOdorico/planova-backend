package com.Planova.Planova.dto;

import lombok.Data;

@Data
public class ComentarioRequestDTO {

    private String contenido;

    private Long usuarioId;
    private Long tareaId;
}