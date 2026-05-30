package com.tulibreria.libreria.repository;

import com.tulibreria.libreria.entity.Inventario;
import com.tulibreria.libreria.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    Inventario findByProducto(Producto producto);

    // Buscar por nombre de producto (contiene texto, ignorando mayúsculas/minúsculas)
    List<Inventario> findByProductoNombreContainingIgnoreCase(String nombre);

    // Buscar por nombre de categoría del producto
    List<Inventario> findByProductoCategoriaNombre(String categoria);
}
