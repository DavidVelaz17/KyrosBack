package com.kyros.demokyros.enums;

import java.util.Arrays;

public enum EstadoAsistencia {

    ASISTENCIA(1),
    FALTA(2),
    JUSTIFICADA(3);

    private final int codigo;

    EstadoAsistencia(int codigo) {
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }

    public static EstadoAsistencia fromCodigo(int codigo) {
        return Arrays.stream(values())
                .filter(estado -> estado.codigo == codigo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Código de estado de asistencia no válido: " + codigo));
    }
}
