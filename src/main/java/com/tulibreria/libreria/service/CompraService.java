package com.tulibreria.libreria.service;

import com.tulibreria.libreria.entity.Compra;
import com.tulibreria.libreria.entity.DetalleCompra;
import com.tulibreria.libreria.entity.Inventario;
import com.tulibreria.libreria.entity.Producto;
import com.tulibreria.libreria.repository.CompraRepository;
import com.tulibreria.libreria.repository.DetalleCompraRepository;
import com.tulibreria.libreria.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CompraService {

    private final CompraRepository compraRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final InventarioRepository inventarioRepository;

    public CompraService(CompraRepository compraRepository,
                         DetalleCompraRepository detalleCompraRepository,
                         InventarioRepository inventarioRepository) {
        this.compraRepository = compraRepository;
        this.detalleCompraRepository = detalleCompraRepository;
        this.inventarioRepository = inventarioRepository;
    }

    public List<Compra> findAll() {
        return compraRepository.findAll();
    }

    public Optional<Compra> findById(Long id) {
        return compraRepository.findById(id);
    }

    @Transactional
    public Compra save(Compra compra) {
        Compra compraGuardada = compraRepository.save(compra);

        for (DetalleCompra detalle : compra.getDetalles()) {
            detalle.setCompra(compraGuardada);
            detalleCompraRepository.save(detalle);

            Producto producto = detalle.getProducto();
            int cantidad = detalle.getCantidad();

            Inventario inventario = inventarioRepository.findByProducto(producto);
            if (inventario != null) {
                inventario.setCantidad(inventario.getCantidad() + cantidad);
            } else {
                Inventario nuevoInventario = new Inventario();
                nuevoInventario.setProducto(producto);
                nuevoInventario.setCantidad(cantidad);
                inventarioRepository.save(nuevoInventario);
            }
        }

        return compraGuardada;
    }

    public void deleteById(Long id) {
        compraRepository.deleteById(id);
    }

    public List<Compra> findByProveedorId(Long proveedorId) {
        return compraRepository.findByProveedorId(proveedorId);
    }

    public List<Compra> findByFecha(LocalDate inicio, LocalDate fin) {
        return compraRepository.findByFechaCompraBetween(inicio, fin);
    }

    public List<Compra> findByProducto(Long productoId) {
        return compraRepository.findByProductoId(productoId);
    }

    public BigDecimal obtenerTotalCompras() {
        return compraRepository.findAll().stream()
                .map(Compra::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal obtenerTotalComprasPorFecha(LocalDate inicio, LocalDate fin) {
        return compraRepository.findByFechaCompraBetween(inicio, fin).stream()
                .map(Compra::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
