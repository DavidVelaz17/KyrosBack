package com.kyros.demokyros.dto;

import com.kyros.demokyros.enums.EstadoAsistencia;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsistenciaDto {

    private Integer idEstudiante;
    private LocalDate fecha;
    private EstadoAsistencia estado;
    /** Quién guardó el pase por última vez. */
    private String nombreUsuario;
    private LocalDateTime fechaHoraRegistro;
}
