package com.tulibreria.libreria.web;

import com.tulibreria.libreria.entity.*;
import com.tulibreria.libreria.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.tulibreria.libreria.exporter.ReporteCompraExcelExporter;
import com.tulibreria.libreria.exporter.ReporteCompraPdfExporter;



@Controller
public class CompraWebController {

    private final ProductoService productoService;
    private final ProveedorService proveedorService;
    private final CompraService compraService;
    private final DetalleCompraService detalleCompraService;
    private final InventarioService inventarioService;

    public CompraWebController(ProductoService productoService,
                               ProveedorService proveedorService,
                               CompraService compraService,
                               DetalleCompraService detalleCompraService,
                               InventarioService inventarioService) {
        this.productoService = productoService;
        this.proveedorService = proveedorService;
        this.compraService = compraService;
        this.detalleCompraService = detalleCompraService;
        this.inventarioService = inventarioService;
    }

    @GetMapping("/compras")
    public String mostrarCompras(Model model, HttpSession session) {
        List<DetalleCompraDTO> carrito = obtenerCarrito(session);
        BigDecimal totalCompra = calcularTotal(carrito);

        model.addAttribute("productos", productoService.findAll());
        model.addAttribute("proveedores", proveedorService.findAll());
        model.addAttribute("carrito", carrito);
        model.addAttribute("totalCompra", totalCompra);
        model.addAttribute("title", "Gestión de Compras");
        model.addAttribute("content", "compras");

        return "layout";
    }

    @PostMapping("/compras/agregar")
    public String agregarProducto(
            @RequestParam Long productoId,
            @RequestParam int cantidad,
            @RequestParam BigDecimal precio,
            HttpSession session) {

        List<DetalleCompraDTO> carrito = obtenerCarrito(session);
        Producto producto = productoService.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        DetalleCompraDTO detalle = new DetalleCompraDTO();
        detalle.setProductoId(productoId);
        detalle.setProductoNombre(producto.getNombre());
        detalle.setCantidad(cantidad);
        detalle.setPrecio(precio);
        detalle.setSubtotal(precio.multiply(new BigDecimal(cantidad)));

        carrito.add(detalle);
        session.setAttribute("carrito", carrito); // Guardar en sesión

        return "redirect:/compras"; // Redireccionar para ver cambios
    }

    @GetMapping("/compras/eliminar/{index}")
    public String eliminarProducto(@PathVariable int index, HttpSession session) {
        List<DetalleCompraDTO> carrito = obtenerCarrito(session);
        if (index >= 0 && index < carrito.size()) {
            carrito.remove(index);
            session.setAttribute("carrito", carrito); // Guardar en sesión
        }
        return "redirect:/compras"; // Redireccionar para ver cambios
    }

    @PostMapping("/compras/finalizar")
    public String finalizarCompra(
            @RequestParam("proveedorId") Long proveedorId,
            HttpSession session) {
        try {
            // Obtener el carrito de la sesión
            List<DetalleCompraDTO> items = (List<DetalleCompraDTO>) session.getAttribute("carrito");

            if (items == null || items.isEmpty()) {
                return "error: Carrito vacío";
            }

            // Validar que el proveedor existe
            Proveedor proveedor = proveedorService.findById(proveedorId)
                    .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

            // Crear la compra
            Compra compra = new Compra();
            compra.setProveedor(proveedor);
            compra.setFechaCompra(LocalDate.now());

            // Calcular el total
            BigDecimal total = items.stream()
                    .map(item -> item.getPrecio().multiply(new BigDecimal(item.getCantidad())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            compra.setTotal(total);

            // Guardar la compra
            Compra compraGuardada = compraService.save(compra);

            // Procesar cada item del carrito
            for (DetalleCompraDTO item : items) {
                Producto producto = productoService.findById(item.getProductoId())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getProductoId()));

                DetalleCompra detalle = new DetalleCompra();
                detalle.setCompra(compraGuardada);
                detalle.setProducto(producto);
                detalle.setCantidad(item.getCantidad());
                detalle.setPrecioUnitario(item.getPrecio());
                detalleCompraService.save(detalle);

                actualizarInventario(producto, item.getCantidad());
            }

            // Limpiar carrito después de finalizar
            session.removeAttribute("carrito");
            return "redirect:/compras/lista";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/compras?error=true";
        }
    }

    private void actualizarInventario(Producto producto, int cantidad) {
        Inventario inventario = inventarioService.findAll().stream()
                .filter(i -> i.getProducto().getId().equals(producto.getId()))
                .findFirst()
                .orElseGet(() -> {
                    Inventario nuevo = new Inventario();
                    nuevo.setProducto(producto);
                    nuevo.setCantidad(0);
                    return nuevo;
                });

        inventario.setCantidad(inventario.getCantidad() + cantidad);
        inventarioService.save(inventario);
    }

    // Métodos auxiliares
    private List<DetalleCompraDTO> obtenerCarrito(HttpSession session) {
        List<DetalleCompraDTO> carrito = (List<DetalleCompraDTO>) session.getAttribute("carrito");
        return carrito != null ? carrito : new ArrayList<>();
    }

    private BigDecimal calcularTotal(List<DetalleCompraDTO> carrito) {
        return carrito.stream()
                .map(DetalleCompraDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void actualizarModelo(Model model, HttpSession session, BigDecimal totalCompra) {
        model.addAttribute("productos", productoService.findAll());
        model.addAttribute("proveedores", proveedorService.findAll());
        model.addAttribute("carrito", obtenerCarrito(session));
        model.addAttribute("totalCompra", totalCompra);
        model.addAttribute("title", "Gestión de Compras");
        model.addAttribute("content", "compras");

    }

    // Clase DTO para el carrito de compras
    public class DetalleCompraDTO {
        private Long productoId;
        private String productoNombre;
        private Integer cantidad;
        private BigDecimal precio;
        private BigDecimal subtotal;

        // Getters y Setters
        public Long getProductoId() {
            return productoId;
        }

        public void setProductoId(Long productoId) {
            this.productoId = productoId;
        }

        public String getProductoNombre() {
            return productoNombre;
        }

        public void setProductoNombre(String productoNombre) {
            this.productoNombre = productoNombre;
        }

        public Integer getCantidad() {
            return cantidad;
        }

        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }

        public BigDecimal getPrecio() {
            return precio;
        }

        public void setPrecio(BigDecimal precio) {
            this.precio = precio;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(BigDecimal subtotal) {
            this.subtotal = subtotal;
        }
    }

    @GetMapping("/compras/reporte/fecha")
    public String comprasPorFecha(@RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                  @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                                  Model model) {
        List<Compra> compras = compraService.findByFecha(inicio, fin);
        model.addAttribute("compras", compras);
        model.addAttribute("criterio", "fecha");
        return "reporte_compras";
    }

    @GetMapping("/compras/reporte/proveedor")
    public String comprasPorProveedor(@RequestParam("idProveedor") Long idProveedor, Model model) {
        List<Compra> compras = compraService.findByProveedorId(idProveedor);
        model.addAttribute("compras", compras);
        model.addAttribute("criterio", "proveedor");
        return "reporte_compras";
    }

    @GetMapping("/compras/reporte/producto")
    public String comprasPorProducto(@RequestParam("idProducto") Long idProducto, Model model) {
        List<Compra> compras = compraService.findByProducto(idProducto);
        model.addAttribute("compras", compras);
        model.addAttribute("criterio", "producto");
        return "reporte_compras";
    }

    @GetMapping("/compras/reportes")
    public String mostrarFormularioFiltros(Model model) {
        model.addAttribute("proveedores", proveedorService.findAll());
        model.addAttribute("productos", productoService.findAll());
        return "formulario_filtros_compras";
    }
    @GetMapping("/compras/exportar/excel")
    public void exportarExcel(@RequestParam("criterio") String criterio, HttpServletResponse response) throws IOException {
        List<Compra> compras = obtenerComprasPorCriterio(criterio);
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_compras.xlsx");

        new ReporteCompraExcelExporter(compras).export(response);
    }

    @GetMapping("/compras/exportar/pdf")
    public void exportarPdf(@RequestParam("criterio") String criterio, HttpServletResponse response) throws IOException {
        List<Compra> compras = obtenerComprasPorCriterio(criterio);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_compras.pdf");

        new ReporteCompraPdfExporter(compras).export(response);
    }

    private List<Compra> obtenerComprasPorCriterio(String criterio) {
        // En un futuro puedes incluir más filtros detallados aquí
        return compraService.findAll(); // Por ahora devuelve todo para prueba
    }

}