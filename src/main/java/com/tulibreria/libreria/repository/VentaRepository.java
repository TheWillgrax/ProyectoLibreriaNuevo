package com.tulibreria.libreria.repository;

import com.tulibreria.libreria.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    // Buscar por cliente
    List<Venta> findByClienteId(Long clienteId);

    // Buscar por rango de fechas
    List<Venta> findByFechaVentaBetween(LocalDate inicio, LocalDate fin);

    // Buscar ventas que incluyan un producto específico
    @Query("SELECT v FROM Venta v JOIN v.detalles d WHERE d.producto.id = :productoId")
    List<Venta> findByProductoId(@Param("productoId") Long productoId);

    @Query("SELECT v.cliente.nombre, SUM(v.total) as totalComprado " +
            "FROM Venta v " +
            "GROUP BY v.cliente.nombre " +
            "ORDER BY totalComprado DESC " +
            "LIMIT 5")
    List<Object[]> encontrarTop5Clientes();




}
