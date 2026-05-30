package com.tulibreria.libreria.web;

import com.tulibreria.libreria.service.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardWebController {

    private final VentaService ventaService;
    private final ClienteService clienteService;
    private final ProductoService productoService;
    private final ProveedorService proveedorService;
    private final CompraService compraService;
    private final DashboardService dashboardService;  // ✅ Agregado

    // ✅ Constructor con DashboardService incluido
    public DashboardWebController(VentaService ventaService,
                                  ClienteService clienteService,
                                  ProductoService productoService,
                                  ProveedorService proveedorService,
                                  CompraService compraService,
                                  DashboardService dashboardService) {
        this.ventaService = ventaService;
        this.clienteService = clienteService;
        this.productoService = productoService;
        this.proveedorService = proveedorService;
        this.compraService = compraService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String mostrarDashboard(
            @RequestParam(name = "fechaInicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,

            @RequestParam(name = "fechaFin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,

            Model model) {

        BigDecimal totalVentas = (fechaInicio != null && fechaFin != null)
                ? ventaService.obtenerTotalVentasPorFecha(fechaInicio, fechaFin)
                : ventaService.obtenerTotalVentas();

        BigDecimal totalCompras = (fechaInicio != null && fechaFin != null)
                ? compraService.obtenerTotalComprasPorFecha(fechaInicio, fechaFin)
                : compraService.obtenerTotalCompras();

        Map<String, BigDecimal> ventasPorMes = (fechaInicio != null && fechaFin != null)
                ? ventaService.obtenerVentasPorMes(fechaInicio, fechaFin)
                : ventaService.obtenerVentasPorMes();

        Map<Integer, BigDecimal> ventasPorAnio = (fechaInicio != null && fechaFin != null)
                ? ventaService.obtenerVentasPorAnio(fechaInicio, fechaFin)
                : ventaService.obtenerVentasPorAnio();

        Map<String, BigDecimal> ventasPorCategoria = (fechaInicio != null && fechaFin != null)
                ? ventaService.obtenerVentasPorCategoria(fechaInicio, fechaFin)
                : ventaService.obtenerVentasPorCategoria();

        List<Map.Entry<String, Integer>> topProductos = (fechaInicio != null && fechaFin != null)
                ? ventaService.obtenerTop5ProductosMasVendidosPorFecha(fechaInicio, fechaFin)
                : ventaService.obtenerTop5ProductosMasVendidos();

        List<Object[]> topClientes = ventaService.obtenerTop5Clientes();

        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("totalVentas", totalVentas);
        model.addAttribute("totalCompras", totalCompras);
        model.addAttribute("ventasPorMes", ventasPorMes);
        model.addAttribute("ventasPorAnio", ventasPorAnio);
        model.addAttribute("ventasPorCategoria", ventasPorCategoria);
        model.addAttribute("topProductos", topProductos);
        model.addAttribute("cantidadClientes", clienteService.countClientes());
        model.addAttribute("cantidadProductos", productoService.countProductos());
        model.addAttribute("cantidadProveedores", proveedorService.countProveedores());
        model.addAttribute("topClientes", ventaService.obtenerTop5Clientes());

        return "dashboard";
    }

    @GetMapping("/dashboard/exportar-pdf")
    public void exportarDashboardPdf(
            @RequestParam(name = "fechaInicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(name = "fechaFin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            HttpServletResponse response) throws IOException {

        dashboardService.exportarPdf(response, fechaInicio, fechaFin);
    }

}
