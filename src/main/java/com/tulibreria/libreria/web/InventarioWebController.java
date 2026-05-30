package com.tulibreria.libreria.web;

import com.tulibreria.libreria.entity.Inventario;
import com.tulibreria.libreria.exporter.ReporteInventarioExcelExporter;
import com.tulibreria.libreria.exporter.ReporteInventarioPdfExporter;
import com.tulibreria.libreria.service.InventarioService;
import com.tulibreria.libreria.service.ProductoService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Controller
public class InventarioWebController {

    private final InventarioService inventarioService;
    private final ProductoService productoService;

    public InventarioWebController(InventarioService inventarioService, ProductoService productoService) {
        this.inventarioService = inventarioService;
        this.productoService = productoService;
    }

    @GetMapping("/inventarios")
    public String mostrarInventarios(Model model) {
        model.addAttribute("inventarios", inventarioService.findAll());
        model.addAttribute("title", "Gestión de Inventarios");
        model.addAttribute("content", "inventarios");
        return "layout";
    }

    @GetMapping("/inventarios/nuevo")
    public String mostrarFormularioNuevoInventario(Model model) {
        Inventario inventario = new Inventario();
        model.addAttribute("inventario", inventario);
        model.addAttribute("productos", productoService.findAll());
        return "inventario_form";
    }

    @GetMapping("/inventarios/editar/{id}")
    public String mostrarFormularioEditarInventario(@PathVariable Long id, Model model) {
        Inventario inventario = inventarioService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID de inventario inválido: " + id));
        model.addAttribute("inventario", inventario);
        model.addAttribute("productos", productoService.findAll());
        return "inventario_form";
    }

    @PostMapping("/inventarios/guardar")
    public String guardarInventario(@ModelAttribute Inventario inventario) {
        inventarioService.save(inventario);
        return "redirect:/inventarios";
    }

    @GetMapping("/inventarios/eliminar/{id}")
    public String eliminarInventario(@PathVariable Long id) {
        inventarioService.deleteById(id);
        return "redirect:/inventarios";
    }

    // =============================
    // REPORTES DE INVENTARIO
    // =============================

    @GetMapping("/inventarios/reporte")
    public String mostrarFormularioReporteInventario() {
        return "inventario_reporte_form";
    }

    @PostMapping("/inventarios/reporte")
    public String generarReporteInventario(
            @RequestParam(required = false) String nombreProducto,
            @RequestParam(required = false) String nombreCategoria,
            Model model) {

        List<Inventario> resultados;

        if (nombreProducto != null && !nombreProducto.isBlank()) {
            resultados = inventarioService.findByProductoNombre(nombreProducto);
            model.addAttribute("criterio", "Producto: " + nombreProducto);
        } else if (nombreCategoria != null && !nombreCategoria.isBlank()) {
            resultados = inventarioService.findByCategoriaNombre(nombreCategoria);
            model.addAttribute("criterio", "Categoría: " + nombreCategoria);
        } else {
            resultados = inventarioService.findAll();
            model.addAttribute("criterio", "Todos");
        }

        model.addAttribute("inventarios", resultados);
        return "reporte_inventario_resultado";
    }

    @GetMapping("/inventarios/reporte/excel")
    public void exportarExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        String header = "Content-Disposition";
        String value = "attachment; filename=reporte_inventario.xlsx";
        response.setHeader(header, value);

        List<Inventario> lista = inventarioService.findAll();
        ReporteInventarioExcelExporter exporter = new ReporteInventarioExcelExporter(lista);
        exporter.exportar(response);
    }

    @GetMapping("/inventarios/reporte/pdf")
    public void exportarPdf(HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        String header = "Content-Disposition";
        String value = "attachment; filename=reporte_inventario.pdf";
        response.setHeader(header, value);

        List<Inventario> lista = inventarioService.findAll();
        ReporteInventarioPdfExporter exporter = new ReporteInventarioPdfExporter(lista);
        exporter.exportar(response);
    }
}
