package com.tulibreria.libreria.repository;

import com.tulibreria.libreria.entity.DetalleCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Long> {
    List<DetalleCompra> findByCompraId(Long compraId);
    List<DetalleCompra> findByProductoId(Long productoId);
}