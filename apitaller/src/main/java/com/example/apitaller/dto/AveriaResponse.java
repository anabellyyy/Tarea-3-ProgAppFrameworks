package com.example.apitaller.dto;

import com.example.apitaller.entities.Averia;
import com.example.apitaller.entities.EstadoReparacion;

import java.time.LocalDateTime;

public record AveriaResponse(
        Long id,
        String descripcion,
        EstadoReparacion estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaUltimaActualizacion,
        Long vehiculoId,
        String matricula,
        Long usuarioId,
        String usuarioEmail
) {
    public static AveriaResponse from(Averia a) {
        return new AveriaResponse(
                a.getId(),
                a.getDescripcion(),
                a.getEstado(),
                a.getFechaCreacion(),
                a.getFechaUltimaActualizacion(),
                a.getVehiculo() != null ? a.getVehiculo().getId() : null,
                a.getVehiculo() != null ? a.getVehiculo().getMatricula() : null,
                a.getUsuario() != null ? a.getUsuario().getId() : null,
                a.getUsuario() != null ? a.getUsuario().getEmail() : null
        );
    }
}