package ec.edu.uta.venta_vehiculos_api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ec.edu.uta.venta_vehiculos_api.dto.VehiculoRequest;
import ec.edu.uta.venta_vehiculos_api.dto.VehiculoResponse;
import ec.edu.uta.venta_vehiculos_api.service.VehiculoService;
import ec.edu.uta.venta_vehiculos_api.client.NotificacionClient;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final VehiculoService servicio;
    private final NotificacionClient avisos;
        @Value("${server.port}")
    private int puerto;

    public VehiculoController(
            VehiculoService servicio,
            NotificacionClient avisos) {
        this.servicio = servicio;
        this.avisos = avisos;
    }

    @GetMapping
    public List<VehiculoResponse> listar(
            @RequestParam(required = false) String marca) {
        return servicio.listar(marca);
    }

    @GetMapping("/{id}")
    public VehiculoResponse obtener(
            @PathVariable int id) {
        return servicio.obtener(id);
    }

        @GetMapping("/instancia")
    public Map<String, Object> instancia() {
        return Map.of(
                "servicio", "venta-vehiculos-api",
                "puerto", puerto);
    }

    @PostMapping
    public ResponseEntity<VehiculoResponse> crear(
            @Valid @RequestBody VehiculoRequest d) {

        var r = servicio.crear(d);

        avisos.enviar(r.idVehiculo(), "REGISTRO", "Vehículo registrado");

        return ResponseEntity.created(
                URI.create("/api/vehiculos/" + r.idVehiculo())
        ).body(r);
    }

    @PutMapping("/{id}")
    public VehiculoResponse actualizar(
            @PathVariable int id,
            @Valid @RequestBody VehiculoRequest d) {

        var r = servicio.actualizar(id, d);

        avisos.enviar(id, "ACTUALIZACION", "Vehículo actualizado");

        return r;
    }

    @PatchMapping(
            value = "/{id}",
            consumes = "application/merge-patch+json"
    )
    public VehiculoResponse precio(
            @PathVariable int id,
            @RequestBody Map<String, Object> d) {

        var r = servicio.precio(id, d);

        avisos.enviar(id, "ACTUALIZACION", "Precio actualizado");

        return r;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable int id) {

        servicio.eliminar(id);

        avisos.enviar(id, "ELIMINACION", "Vehículo eliminado");

        return ResponseEntity.noContent().build();
    }
}