package com.tulibreria.libreria.service;

import com.tulibreria.libreria.entity.DetalleCompra;
import com.tulibreria.libreria.repository.DetalleCompraRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DetalleCompraService {

    private final DetalleCompraRepository detalleCompraRepository;

    public DetalleCompraService(DetalleCompraRepository detalleCompraRepository) {
        this.detalleCompraRepository = detalleCompraRepository;
    }

    public List<DetalleCompra> findAll() {
        return detalleCompraRepository.findAll();
    }

    public Optional<DetalleCompra> findById(Long id) {
        return detalleCompraRepository.findById(id);
    }

    public DetalleCompra save(DetalleCompra detalleCompra) {
        return detalleCompraRepository.save(detalleCompra);
    }

    public void deleteById(Long id) {
        detalleCompraRepository.deleteById(id);
    }

    public List<DetalleCompra> findByCompraId(Long compraId) {
        return detalleCompraRepository.findByCompraId(compraId);
    }

    public List<DetalleCompra> findByProductoId(Long productoId) {
        return detalleCompraRepository.findByProductoId(productoId);
    }
}