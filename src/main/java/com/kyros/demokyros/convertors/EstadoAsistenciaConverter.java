package com.kyros.demokyros.convertors;

import com.kyros.demokyros.enums.EstadoAsistencia;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EstadoAsistenciaConverter implements AttributeConverter<EstadoAsistencia, Integer> {

    @Override
    public Integer convertToDatabaseColumn(EstadoAsistencia estado) {
        return estado == null ? null : estado.getCodigo();
    }

    @Override
    public EstadoAsistencia convertToEntityAttribute(Integer codigo) {
        return codigo == null ? null : EstadoAsistencia.fromCodigo(codigo);
    }
}
