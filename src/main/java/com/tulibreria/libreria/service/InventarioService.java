package com.tulibreria.libreria.service;

import com.tulibreria.libreria.entity.Inventario;
import com.tulibreria.libreria.repository.InventarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InventarioService {

    private final InventarioRepository inventarioRepository;

    public InventarioService(InventarioRepository inventarioRepository) {
        this.inventarioRepository = inventarioRepository;
    }

    public List<Inventario> findAll() {
        return inventarioRepository.findAll();
    }

    public Optional<Inventario> findById(Long id) {
        return inventarioRepository.findById(id);
    }

    public Inventario save(Inventario inventario) {
        return inventarioRepository.save(inventario);
    }

    public void deleteById(Long id) {
        inventarioRepository.deleteById(id);
    }

    // NUEVOS MÉTODOS PARA FILTRO EN REPORTES

    public List<Inventario> findByProductoNombre(String nombre) {
        return inventarioRepository.findByProductoNombreContainingIgnoreCase(nombre);
    }

    public List<Inventario> findByCategoriaNombre(String categoria) {
        return inventarioRepository.findByProductoCategoriaNombre(categoria);
    }
}
