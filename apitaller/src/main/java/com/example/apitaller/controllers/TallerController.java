
package com.example.apitaller.controllers;

import com.example.apitaller.entities.Taller;
import com.example.apitaller.entities.Vehiculo;
import com.example.apitaller.repositories.TallerRepository;
import com.example.apitaller.repositories.VehiculoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/talleres")
public class TallerController {

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private TallerRepository tallerRepository;

    // ==========================================
    // OPERACIONES CON TALLERES
    // ==========================================

    // Listar todos los talleres
    @GetMapping
    public List<Taller> listarTalleres() {
        return tallerRepository.findAll();
    }

    // Obtener un taller por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Taller> obtenerTallerPorId(@PathVariable Long id) {

        return tallerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Crear un nuevo taller
    @PostMapping
    public ResponseEntity<Taller> crearTaller(@RequestBody Taller taller) {

        Taller nuevoTaller = tallerRepository.save(taller);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nuevoTaller);
    }

    // Actualizar un taller existente
    @PutMapping("/{id}")
    public ResponseEntity<Taller> actualizarTaller(
            @PathVariable Long id,
            @RequestBody Taller tallerDetalles) {

        return tallerRepository.findById(id)
                .map(tallerExistente -> {

                    tallerExistente.setNombre(tallerDetalles.getNombre());
                    tallerExistente.setLocalidad(tallerDetalles.getLocalidad());

                    Taller tallerActualizado =
                            tallerRepository.save(tallerExistente);

                    return ResponseEntity.ok(tallerActualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar un taller
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTaller(@PathVariable Long id) {

        if (!tallerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        tallerRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // OPERACIONES CON VEHÍCULOS
    // ==========================================

    // Listar todos los vehículos
    @GetMapping("/vehiculos")
    public List<Vehiculo> listarVehiculos() {

        return vehiculoRepository.findAll();
    }

    // Obtener un vehículo por su ID
    @GetMapping("/vehiculos/{id}")
    public ResponseEntity<Vehiculo> obtenerVehiculoPorId(
            @PathVariable Long id) {

        return vehiculoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Crear un vehículo
    @PostMapping("/vehiculos")
    public ResponseEntity<Vehiculo> crearVehiculo(
            @RequestBody Vehiculo vehiculo) {

        Vehiculo nuevoVehiculo = vehiculoRepository.save(vehiculo);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nuevoVehiculo);
    }

    // Actualizar un vehículo
    @PutMapping("/vehiculos/{id}")
    public ResponseEntity<Vehiculo> actualizarVehiculo(
            @PathVariable Long id,
            @RequestBody Vehiculo vehiculoDetalles) {

        return vehiculoRepository.findById(id)
                .map(vehiculoExistente -> {

                    vehiculoExistente.setMarca(vehiculoDetalles.getMarca());
                    vehiculoExistente.setModelo(vehiculoDetalles.getModelo());

                    Vehiculo vehiculoActualizado =
                            vehiculoRepository.save(vehiculoExistente);

                    return ResponseEntity.ok(vehiculoActualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar un vehículo
    @DeleteMapping("/vehiculos/{id}")
    public ResponseEntity<Void> eliminarVehiculo(@PathVariable Long id) {

        if (!vehiculoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        vehiculoRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // RELACIONES ENTRE TALLERES Y VEHÍCULOS
    // ==========================================

    // Asignar un vehículo a un taller
    @PostMapping("/{idTaller}/vehiculos/{idVehiculo}")
    public ResponseEntity<Vehiculo> asignarVehiculoATaller(
            @PathVariable Long idTaller,
            @PathVariable Long idVehiculo) {

        Optional<Taller> tallerOpt =
                tallerRepository.findById(idTaller);

        if (tallerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Optional<Vehiculo> vehiculoOpt =
                vehiculoRepository.findById(idVehiculo);

        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Vehiculo vehiculo = vehiculoOpt.get();

        vehiculo.setTaller(tallerOpt.get());

        Vehiculo vehiculoGuardado =
                vehiculoRepository.save(vehiculo);

        return ResponseEntity.ok(vehiculoGuardado);
    }

    // Quitar un vehículo de un taller
    @DeleteMapping("/{idTaller}/vehiculos/{idVehiculo}")
    public ResponseEntity<Void> quitarVehiculoDeTaller(
            @PathVariable Long idTaller,
            @PathVariable Long idVehiculo) {

        Optional<Taller> tallerOpt =
                tallerRepository.findById(idTaller);

        if (tallerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Optional<Vehiculo> vehiculoOpt =
                vehiculoRepository.findById(idVehiculo);

        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Vehiculo vehiculo = vehiculoOpt.get();

        // Comprobar que el vehículo pertenece al taller
        if (vehiculo.getTaller() != null
                && vehiculo.getTaller().getId().equals(idTaller)) {

            vehiculo.setTaller(null);

            vehiculoRepository.save(vehiculo);

            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
