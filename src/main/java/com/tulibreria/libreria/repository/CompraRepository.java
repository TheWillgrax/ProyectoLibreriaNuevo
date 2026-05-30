package com.tulibreria.libreria.repository;

import com.tulibreria.libreria.entity.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CompraRepository extends JpaRepository<Compra, Long> {

    // Buscar por proveedor
    List<Compra> findByProveedorId(Long proveedorId);

    // Buscar por rango de fechas
    List<Compra> findByFechaCompraBetween(LocalDate inicio, LocalDate fin);

    // Buscar compras que incluyen un producto específico
    @Query("SELECT c FROM Compra c JOIN c.detalles d WHERE d.producto.id = :productoId")
    List<Compra> findByProductoId(@Param("productoId") Long productoId);
}
