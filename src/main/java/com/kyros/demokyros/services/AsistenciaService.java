package com.kyros.demokyros.services;

import com.kyros.demokyros.dto.AsistenciaDto;
import com.kyros.demokyros.entity.Asistencia;
import com.kyros.demokyros.entity.Estudiante;
import com.kyros.demokyros.entity.Usuario;
import com.kyros.demokyros.enums.EstatusEstudiante;
import com.kyros.demokyros.exception.ResourceNotFoundException;
import com.kyros.demokyros.form.PaseListaForm;
import com.kyros.demokyros.repository.AsistenciaRepository;
import com.kyros.demokyros.repository.EstudianteRepository;
import com.kyros.demokyros.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AsistenciaService {

    private static final ZoneId ZONA_MEXICO = ZoneId.of("America/Mexico_City");

    private final AsistenciaRepository repository;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final GrupoService grupoService;

    public List<AsistenciaDto> getAsistenciaHoy(Integer idGrupo) {
        grupoService.findEntity(idGrupo);
        return toDtos(repository.findByIdGrupoAndFecha(idGrupo, hoy()));
    }

    public List<AsistenciaDto> getHistorial(Integer idGrupo) {
        grupoService.findEntity(idGrupo);
        return toDtos(repository.findByIdGrupoOrderByFechaAsc(idGrupo));
    }

    // Upsert por (grupo, alumno, hoy): volver a guardar el pase de hoy corrige lo anterior en vez
    // de duplicarlo. La fecha la pone el servidor (solo se pasa lista del día) y el usuario se toma
    // del JWT, como en PagoService/EgresoService.
    @Transactional
    public List<AsistenciaDto> guardarPaseHoy(Integer idGrupo, PaseListaForm form) {
        grupoService.findEntity(idGrupo);
        LocalDate hoy = hoy();
        LocalDateTime ahora = LocalDateTime.now(ZONA_MEXICO);
        Usuario usuario = usuarioActual();

        Map<Integer, Estudiante> alumnosActivos = estudianteRepository.findByIdGrupo(idGrupo).stream()
                .filter(estudiante -> estudiante.getEstatus() == EstatusEstudiante.ACTIVO)
                .collect(Collectors.toMap(Estudiante::getIdEstudiante, Function.identity()));
        Map<Integer, Asistencia> existentes = repository.findByIdGrupoAndFecha(idGrupo, hoy).stream()
                .collect(Collectors.toMap(Asistencia::getIdEstudiante, Function.identity()));

        Set<Integer> vistos = new HashSet<>();
        List<Asistencia> aGuardar = new ArrayList<>();
        for (PaseListaForm.Registro registro : form.getRegistros()) {
            Integer idEstudiante = registro.getIdEstudiante();
            if (!vistos.add(idEstudiante)) {
                throw new IllegalArgumentException("El alumno " + idEstudiante + " aparece más de una vez en el pase de lista");
            }
            if (!alumnosActivos.containsKey(idEstudiante)) {
                throw new IllegalArgumentException("El alumno " + idEstudiante + " no es un alumno activo de este grupo");
            }
            Asistencia asistencia = existentes.get(idEstudiante);
            if (asistencia == null) {
                asistencia = Asistencia.builder()
                        .idGrupo(idGrupo)
                        .idEstudiante(idEstudiante)
                        .fecha(hoy)
                        .build();
            }
            asistencia.setEstado(registro.getEstado());
            asistencia.setIdUsuario(usuario.getIdUsuario());
            asistencia.setFechaHoraRegistro(ahora);
            aGuardar.add(asistencia);
        }
        repository.saveAll(aGuardar);
        return toDtos(repository.findByIdGrupoAndFecha(idGrupo, hoy));
    }

    private LocalDate hoy() {
        return LocalDate.now(ZONA_MEXICO);
    }

    private Usuario usuarioActual() {
        String usuarioActual = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepository.findByUsuario(usuarioActual)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + usuarioActual));
    }

    // Una sola consulta de usuarios para todas las filas, en vez de una por fila.
    private List<AsistenciaDto> toDtos(List<Asistencia> asistencias) {
        Set<Integer> idsUsuario = asistencias.stream().map(Asistencia::getIdUsuario).collect(Collectors.toSet());
        Map<Integer, String> nombres = usuarioRepository.findAllById(idsUsuario).stream()
                .collect(Collectors.toMap(Usuario::getIdUsuario, Usuario::getNombreUsuario));
        return asistencias.stream()
                .map(asistencia -> AsistenciaDto.builder()
                        .idEstudiante(asistencia.getIdEstudiante())
                        .fecha(asistencia.getFecha())
                        .estado(asistencia.getEstado())
                        .nombreUsuario(nombres.get(asistencia.getIdUsuario()))
                        .fechaHoraRegistro(asistencia.getFechaHoraRegistro())
                        .build())
                .toList();
    }
}
