package com.kyros.demokyros.form;

import com.kyros.demokyros.enums.EstadoAsistencia;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/** El pase de lista siempre es del día de hoy: la fecha la pone el servidor, no el cliente. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaseListaForm {

    @NotEmpty(message = "El pase de lista no tiene alumnos")
    @Valid
    private List<Registro> registros;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Registro {

        @NotNull(message = "El alumno es obligatorio")
        private Integer idEstudiante;

        @NotNull(message = "El estado de asistencia es obligatorio")
        private EstadoAsistencia estado;
    }
}
