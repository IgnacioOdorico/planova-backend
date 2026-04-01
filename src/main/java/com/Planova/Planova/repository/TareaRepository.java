package com.Planova.Planova.repository;

import com.Planova.Planova.model.Tarea;
import com.Planova.Planova.model.Proyecto;
import com.Planova.Planova.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByProyecto(Proyecto proyecto);

    Optional<Tarea> findByIdAndProyecto(Long id, Proyecto proyecto);

    List<Tarea> findByProyectoUsuario(Usuario usuario);
}