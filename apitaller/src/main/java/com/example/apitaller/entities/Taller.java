package com.example.apitaller.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Entity
public class Taller {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

private Long id;
private String nombre;
private String localidad;


@OneToMany(mappedBy = "taller",cascade = CascadeType.ALL,  orphanRemoval = true)

private List<Vehiculo> vehiculos = new ArrayList<>();



}
