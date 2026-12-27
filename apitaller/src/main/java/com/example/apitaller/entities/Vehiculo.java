package com.example.apitaller.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehiculo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"averias", "taller"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "La matrícula es obligatoria")
    @Pattern(
            regexp = "^[0-9]{4}[B-DF-HJ-NP-TV-Z]{3}$",
            message = "Formato de matrícula no válido"
    )
    @Column(nullable = false, unique = true, length = 20)
    private String matricula;

    @NotBlank(message = "El modelo es obligatorio")
    @Column(nullable = false, length = 100)
    private String modelo;

    @NotNull(message = "La fecha de matriculación es obligatoria")
    @PastOrPresent(message = "La fecha de matriculación no puede ser futura")
    @Column(nullable = false)
    private LocalDate fechaMatriculacion;

    @OneToMany(
            mappedBy = "vehiculo",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true
    )
    @JsonManagedReference
    private List<Averia> averias = new ArrayList<>();

    // Mantener si tu TallerController actual sigue usando vehiculo.getTaller()
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taller_id")
    private Taller taller;

    public void addAveria(Averia averia) {
        averias.add(averia);
        averia.setVehiculo(this);
    }

    public void removeAveria(Averia averia) {
        averias.remove(averia);
        averia.setVehiculo(null);
    }
}