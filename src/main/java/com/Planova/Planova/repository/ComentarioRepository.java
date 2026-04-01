package com.Planova.Planova.repository;

import com.Planova.Planova.model.Comentario;
import com.Planova.Planova.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    List<Comentario> findByTarea(Tarea tarea);

    Optional<Comentario> findByIdAndTarea(Long id, Tarea tarea);
}