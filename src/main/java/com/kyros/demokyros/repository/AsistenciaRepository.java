package com.kyros.demokyros.repository;

import com.kyros.demokyros.entity.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    List<Asistencia> findByIdGrupoAndFecha(Integer idGrupo, LocalDate fecha);

    List<Asistencia> findByIdGrupoOrderByFechaAsc(Integer idGrupo);
}
