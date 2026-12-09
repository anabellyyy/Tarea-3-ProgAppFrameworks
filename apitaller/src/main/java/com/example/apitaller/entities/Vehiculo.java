
package com.example.apitaller.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Entidad que representa los vehículos del taller.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "vehiculos")
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String marca;
    private String modelo;
    private String averia;
    private String estado;

    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private LocalDate fechaModificacion;

    /**
     * Relación: muchos vehículos pueden pertenecer a un taller.
     */
    @ManyToOne
    @JoinColumn(name = "taller_id")
    private Taller taller;
}
