package ec.edu.uta.venta_vehiculos_api.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ec.edu.uta.venta_vehiculos_api.model.Vehiculo;

public interface VehiculoRepository
        extends JpaRepository<Vehiculo, Integer> {

    Optional<Vehiculo> findByPlaca(String placa);

    Optional<Vehiculo> findByChasis(String chasis);

    List<Vehiculo> findByMarcaContainingIgnoreCase(String marca);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehiculo v WHERE v.idVehiculo = :id")
    Optional<Vehiculo> bloquear(@Param("id") Integer id);
}