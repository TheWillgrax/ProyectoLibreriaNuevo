package com.tulibreria.libreria.web;

import com.tulibreria.libreria.entity.*;
import com.tulibreria.libreria.exporter.FacturaPdfExporter;
import com.tulibreria.libreria.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.tulibreria.libreria.exporter.ReporteVentaExcelExporter;
import com.tulibreria.libreria.exporter.ReporteVentaPdfExporter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;


@Controller
public class VentaWebController {

    private final ProductoService productoService;
    private final ClienteService clienteService;
    private final VentaService ventaService;
    private final DetalleVentaService detalleVentaService;
    private final InventarioService inventarioService;

    public VentaWebController(ProductoService productoService,
                              ClienteService clienteService,
                              VentaService ventaService,
                              DetalleVentaService detalleVentaService,
                               InventarioService inventarioService) {
        this.productoService = productoService;
        this.clienteService = clienteService;
        this.ventaService = ventaService;
        this.detalleVentaService = detalleVentaService;
        this.inventarioService = inventarioService;
    }

    @GetMapping("/ventas")
    public String mostrarVentas(Model model, HttpSession session) {
        List<DetalleVentaDTO> carrito = obtenerCarrito(session);
        BigDecimal totalVenta = calcularTotal(carrito);

        model.addAttribute("productos", productoService.findAll());
        model.addAttribute("clientes", clienteService.findAll());
        model.addAttribute("carrito", carrito);
        model.addAttribute("totalVenta", totalVenta);
        model.addAttribute("title", "Gestión de Ventas");
        model.addAttribute("content", "ventas");

        return "layout";
    }

    @PostMapping("/ventas/agregar")
    public String agregarProducto(
            @RequestParam Long productoId,
            @RequestParam int cantidad,
            HttpSession session) { // <- Elimina el parámetro "precio"

        List<DetalleVentaDTO> carrito = obtenerCarrito(session);
        Producto producto = productoService.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        DetalleVentaDTO detalle = new DetalleVentaDTO();
        detalle.setProductoId(productoId);
        detalle.setProductoNombre(producto.getNombre());
        detalle.setCantidad(cantidad);
        detalle.setPrecio(producto.getPrecio()); // <- Precio desde BD
        detalle.setSubtotal(producto.getPrecio().multiply(new BigDecimal(cantidad)));

        carrito.add(detalle);
        session.setAttribute("carrito", carrito);

        return "redirect:/ventas";
    }

    @GetMapping("/ventas/eliminar/{index}")
    public String eliminarProducto(@PathVariable int index, HttpSession session) {
        List<DetalleVentaDTO> carrito = obtenerCarrito(session);
        if (index >= 0 && index < carrito.size()) {
            carrito.remove(index);
            session.setAttribute("carrito", carrito); // Guardar en sesión
        }
        return "redirect:/ventas"; // Redireccionar para ver cambios
    }


    private void actualizarInventario(Producto producto, int cantidad) {
        // Buscar el inventario del producto
        Inventario inventario = inventarioService.findAll().stream()
                .filter(i -> i.getProducto().getId().equals(producto.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Producto no encontrado en el inventario")); // Fallar si no existe

        // Validar que la cantidad en inventario sea suficiente
        if (inventario.getCantidad() < cantidad) {
            throw new RuntimeException("Cantidad insuficiente en inventario");
        }

        // Actualizar y guardar solo si pasa las validaciones
        inventario.setCantidad(inventario.getCantidad() - cantidad);
        inventarioService.save(inventario);
    }

    // Métodos auxiliares
    private List<DetalleVentaDTO> obtenerCarrito(HttpSession session) {
        List<DetalleVentaDTO> carrito = (List<DetalleVentaDTO>) session.getAttribute("carrito");
        return carrito != null ? carrito : new ArrayList<>();
    }

    private BigDecimal calcularTotal(List<DetalleVentaDTO> carrito) {
        return carrito.stream()
                .map(DetalleVentaDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    private void actualizarModelo(Model model, HttpSession session, BigDecimal totalVenta) {
        model.addAttribute("productos", productoService.findAll());
        model.addAttribute("clientes", clienteService.findAll());
        model.addAttribute("carrito", obtenerCarrito(session));
        model.addAttribute("totalVenta", totalVenta);
        model.addAttribute("title", "Gestión de Ventas");
        model.addAttribute("content", "ventas");

    }

    // Clase DTO para el carrito de ventas
    public class DetalleVentaDTO {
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

    @GetMapping("/ventas/reportes")
    public String mostrarFormularioFiltrosVentas(Model model) {
        model.addAttribute("clientes", clienteService.findAll());
        model.addAttribute("productos", productoService.findAll());
        return "formulario_filtros_ventas";
    }

    @GetMapping("/ventas/reporte/fecha")
    public String ventasPorFecha(@RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                 @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                                 Model model) {
        List<Venta> ventas = ventaService.findByFecha(inicio, fin);
        model.addAttribute("ventas", ventas);
        model.addAttribute("criterio", "fecha");
        return "reporte_ventas";
    }

    @GetMapping("/ventas/reporte/cliente")
    public String ventasPorCliente(@RequestParam("idCliente") Long idCliente, Model model) {
        List<Venta> ventas = ventaService.findByClienteId(idCliente);
        model.addAttribute("ventas", ventas);
        model.addAttribute("criterio", "cliente");
        return "reporte_ventas";
    }

    @GetMapping("/ventas/reporte/producto")
    public String ventasPorProducto(@RequestParam("idProducto") Long idProducto, Model model) {
        List<Venta> ventas = ventaService.findByProducto(idProducto);
        model.addAttribute("ventas", ventas);
        model.addAttribute("criterio", "producto");
        return "reporte_ventas";
    }

    @GetMapping("/ventas/exportar/excel")
    public void exportarVentasExcel(@RequestParam("criterio") String criterio, HttpServletResponse response) throws IOException {
        List<Venta> ventas = obtenerVentasPorCriterio(criterio);
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_ventas.xlsx");

        new ReporteVentaExcelExporter(ventas).export(response);
    }

    @GetMapping("/ventas/exportar/pdf")
    public void exportarVentasPdf(@RequestParam("criterio") String criterio, HttpServletResponse response) throws IOException {
        List<Venta> ventas = obtenerVentasPorCriterio(criterio);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_ventas.pdf");

        new ReporteVentaPdfExporter(ventas).export(response);
    }

    private List<Venta> obtenerVentasPorCriterio(String criterio) {
        // Aquí puedes adaptar según filtro aplicado, por ahora devolvemos todas
        return ventaService.findAll();
    }

    @GetMapping("/ventas/factura/{id}")
    public void generarFacturaPdf(@PathVariable Long id, HttpServletResponse response) throws IOException {
        Venta venta = ventaService.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));

        List<DetalleVenta> detalles = detalleVentaService.findByVentaId(id);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=factura_venta_" + id + ".pdf");

        FacturaPdfExporter exporter = new FacturaPdfExporter(venta, detalles);
        exporter.exportar(response);
    }

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/pagarTarjeta")
    public String pagarTarjeta(@RequestParam String cardNumber,
                               @RequestParam String expirationDate,
                               @RequestParam String securityCode,
                               @RequestParam BigDecimal amount,
                               @RequestParam String companyAccountNumber, Model model) {

        paymentService.pagarConTarjeta(cardNumber, expirationDate, securityCode, amount, companyAccountNumber)
                .subscribe(response -> {
                    model.addAttribute("response", response);
                });

        return "resultadoPago";
    }

    @PostMapping("/pagarCuenta")
    public String pagarCuenta(@RequestParam String accountNumber,
                              @RequestParam String securityPin,
                              @RequestParam BigDecimal amount,
                              @RequestParam String companyAccountNumber, Model model) {

        paymentService.pagarConCuenta(accountNumber, securityPin, amount, companyAccountNumber)
                .subscribe(response -> {
                    model.addAttribute("response", response);
                });

        return "resultadoPago";
    }

    @PostMapping("/guardarVenta")
    public String guardarVenta(@ModelAttribute Venta venta, Model model) {

        if (venta.getMetodoPago() == MetodoPago.TARJETA) {
            paymentService.pagarConTarjeta(
                    venta.getCardNumber(),
                    venta.getExpirationDate(),
                    venta.getSecurityCode(),
                    venta.getTotal(),
                    "6408060738"  // número de cuenta de la compañía
            ).block();
        } else if (venta.getMetodoPago() == MetodoPago.CUENTA_BANCARIA) {
            paymentService.pagarConCuenta(
                    venta.getAccountNumber(),
                    venta.getSecurityPin(),
                    venta.getTotal(),
                    "6408060738"
            ).block();
        }

        ventaService.guardarVenta(venta);
        return "redirect:/ventas";
    }

    @PostMapping("/ventas/finalizar")
    public String finalizarVenta(
            @RequestParam("clienteId") Long clienteId,
            @RequestParam("metodoPago") MetodoPago metodoPago,
            @RequestParam(value = "cardNumber", required = false) String cardNumber,
            @RequestParam(value = "expirationDate", required = false) String expirationDate,
            @RequestParam(value = "securityCode", required = false) String securityCode,
            @RequestParam(value = "accountNumber", required = false) String accountNumber,
            @RequestParam(value = "securityPin", required = false) String securityPin,
            HttpSession session) {

        try {
            List<DetalleVentaDTO> items = obtenerCarrito(session);
            if (items == null || items.isEmpty()) {
                return "redirect:/ventas?error=carrito";
            }

            Cliente cliente = clienteService.findById(clienteId)
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

            Venta venta = new Venta();
            venta.setCliente(cliente);
            venta.setFechaVenta(LocalDate.now());
            venta.setMetodoPago(metodoPago);

            BigDecimal total = items.stream()
                    .map(item -> item.getPrecio().multiply(new BigDecimal(item.getCantidad())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            venta.setTotal(total);

            String companyAccountNumber = "6408060738";

            if (metodoPago == MetodoPago.TARJETA) {
                venta.setCardNumber(cardNumber);
                venta.setExpirationDate(expirationDate);
                venta.setSecurityCode(securityCode);
                paymentService.pagarConTarjeta(cardNumber, expirationDate, securityCode, total, companyAccountNumber).block();
            } else if (metodoPago == MetodoPago.CUENTA_BANCARIA) {
                venta.setAccountNumber(accountNumber);
                venta.setSecurityPin(securityPin);
                paymentService.pagarConCuenta(accountNumber, securityPin, total, companyAccountNumber).block();
            }

            Venta ventaGuardada = ventaService.save(venta);

            for (DetalleVentaDTO item : items) {
                Producto producto = productoService.findById(item.getProductoId())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getProductoId()));

                DetalleVenta detalle = new DetalleVenta();
                detalle.setVenta(ventaGuardada);
                detalle.setProducto(producto);
                detalle.setCantidad(item.getCantidad());
                detalle.setPrecioUnitario(item.getPrecio());
                detalleVentaService.save(detalle);

                actualizarInventario(producto, item.getCantidad());
            }

            session.removeAttribute("carrito");
            return "redirect:/ventas/lista";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/ventas?error=true";
        }
    }



}