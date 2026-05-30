package com.tulibreria.libreria.service;

import com.tulibreria.libreria.entity.Venta;
import com.tulibreria.libreria.repository.VentaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;

    public VentaService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    public Optional<Venta> findById(Long id) {
        return ventaRepository.findById(id);
    }

    public Venta save(Venta venta) {
        return ventaRepository.save(venta);
    }

    public void deleteById(Long id) {
        ventaRepository.deleteById(id);
    }

    public List<Venta> findByClienteId(Long clienteId) {
        return ventaRepository.findByClienteId(clienteId);
    }

    public List<Venta> findByFecha(LocalDate inicio, LocalDate fin) {
        return ventaRepository.findByFechaVentaBetween(inicio, fin);
    }

    public List<Venta> findByProducto(Long productoId) {
        return ventaRepository.findByProductoId(productoId);
    }

    // ---------------------- MÉTODOS GENERALES ------------------------

    public BigDecimal obtenerTotalVentas() {
        return ventaRepository.findAll().stream()
                .map(Venta::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, BigDecimal> obtenerVentasPorMes() {
        return ventaRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        v -> v.getFechaVenta().getMonth().toString(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Venta::getTotal, BigDecimal::add)
                ));
    }

    public Map<Integer, BigDecimal> obtenerVentasPorAnio() {
        return ventaRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        v -> v.getFechaVenta().getYear(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Venta::getTotal, BigDecimal::add)
                ));
    }

    public Map<String, BigDecimal> obtenerVentasPorCategoria() {
        return ventaRepository.findAll().stream()
                .flatMap(v -> v.getDetalles().stream())
                .collect(Collectors.groupingBy(
                        d -> d.getProducto().getCategoria().getNombre(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO,
                                d -> d.getProducto().getPrecio().multiply(BigDecimal.valueOf(d.getCantidad())),
                                BigDecimal::add)
                ));
    }

    public List<Map.Entry<String, Integer>> obtenerTop5ProductosMasVendidos() {
        return ventaRepository.findAll().stream()
                .flatMap(v -> v.getDetalles().stream())
                .collect(Collectors.groupingBy(
                        d -> d.getProducto().getNombre(),
                        Collectors.summingInt(d -> d.getCantidad())
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    // ---------------------- MÉTODOS POR FECHA ------------------------

    public BigDecimal obtenerTotalVentasPorFecha(LocalDate inicio, LocalDate fin) {
        return ventaRepository.findByFechaVentaBetween(inicio, fin).stream()
                .map(Venta::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, BigDecimal> obtenerVentasPorMes(LocalDate inicio, LocalDate fin) {
        return ventaRepository.findByFechaVentaBetween(inicio, fin).stream()
                .collect(Collectors.groupingBy(
                        v -> v.getFechaVenta().getMonth().toString(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Venta::getTotal, BigDecimal::add)
                ));
    }

    public Map<Integer, BigDecimal> obtenerVentasPorAnio(LocalDate inicio, LocalDate fin) {
        return ventaRepository.findByFechaVentaBetween(inicio, fin).stream()
                .collect(Collectors.groupingBy(
                        v -> v.getFechaVenta().getYear(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Venta::getTotal, BigDecimal::add)
                ));
    }

    public Map<String, BigDecimal> obtenerVentasPorCategoria(LocalDate inicio, LocalDate fin) {
        return ventaRepository.findByFechaVentaBetween(inicio, fin).stream()
                .flatMap(v -> v.getDetalles().stream())
                .collect(Collectors.groupingBy(
                        d -> d.getProducto().getCategoria().getNombre(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO,
                                d -> d.getProducto().getPrecio().multiply(BigDecimal.valueOf(d.getCantidad())),
                                BigDecimal::add)
                ));
    }

    public List<Map.Entry<String, Integer>> obtenerTop5ProductosMasVendidosPorFecha(LocalDate inicio, LocalDate fin) {
        return ventaRepository.findByFechaVentaBetween(inicio, fin).stream()
                .flatMap(v -> v.getDetalles().stream())
                .collect(Collectors.groupingBy(
                        d -> d.getProducto().getNombre(),
                        Collectors.summingInt(d -> d.getCantidad())
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    public List<Object[]> obtenerTop5Clientes() {
        return ventaRepository.encontrarTop5Clientes();
    }

    public void guardarVenta(Venta venta) {
        ventaRepository.save(venta);
    }



}
