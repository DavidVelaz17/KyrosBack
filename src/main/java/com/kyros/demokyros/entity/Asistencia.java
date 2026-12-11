package com.kyros.demokyros.entity;

import com.kyros.demokyros.convertors.EstadoAsistenciaConverter;
import com.kyros.demokyros.enums.EstadoAsistencia;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Un renglón del pase de lista: el estado de un alumno en un grupo un día dado. */
@Entity
@Table(name = "asistencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asistencia", nullable = false, updatable = false)
    private Integer idAsistencia;

    @Column(name = "id_grupo", nullable = false)
    private Integer idGrupo;

    @Column(name = "id_estudiante", nullable = false)
    private Integer idEstudiante;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Convert(converter = EstadoAsistenciaConverter.class)
    @Column(name = "estado", nullable = false, columnDefinition = "smallint")
    private EstadoAsistencia estado;

    // Quién guardó el pase por última vez.
    @Column(name = "id_usuario", nullable = false)
    private Integer idUsuario;

    // Hora local de México, igual que Egreso.fechaHoraEgreso.
    @Column(name = "fecha_hora_registro", nullable = false)
    private LocalDateTime fechaHoraRegistro;
}
