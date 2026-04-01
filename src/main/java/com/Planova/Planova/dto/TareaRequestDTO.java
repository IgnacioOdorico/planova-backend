package com.Planova.Planova.dto;

import com.Planova.Planova.model.Estado;
import com.Planova.Planova.model.Prioridad;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TareaRequestDTO {

    private String titulo;
    private String descripcion;

    private Estado estado;
    private Prioridad prioridad;

    private LocalDateTime fechaVencimiento;

    private Long proyectoId;
}