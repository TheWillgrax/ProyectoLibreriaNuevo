package com.tulibreria.libreria.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import java.awt.Color;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class DashboardService {

    private final VentaService ventaService;
    private final ClienteService clienteService;
    private final ProductoService productoService;
    private final ProveedorService proveedorService;
    private final CompraService compraService;

    public DashboardService(VentaService ventaService,
                            ClienteService clienteService,
                            ProductoService productoService,
                            ProveedorService proveedorService,
                            CompraService compraService) {
        this.ventaService = ventaService;
        this.clienteService = clienteService;
        this.productoService = productoService;
        this.proveedorService = proveedorService;
        this.compraService = compraService;
    }

    public void exportarPdf(HttpServletResponse response, LocalDate fechaInicio, LocalDate fechaFin) throws IOException {
        response.setContentType("application/pdf");
        String fechaActual = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        response.setHeader("Content-Disposition", "attachment; filename=dashboard_" + fechaActual + ".pdf");

        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, Color.BLUE);
            Font headerFont = new Font(Font.HELVETICA, 14, Font.BOLD);
            Font textFont = new Font(Font.HELVETICA, 12);

            Paragraph title = new Paragraph("📊 Reporte de Dashboard", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph("Generado el: " + fechaActual, textFont));

            if (fechaInicio != null && fechaFin != null) {
                document.add(new Paragraph("Rango de fechas: " + fechaInicio + " al " + fechaFin, textFont));
            }

            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph(" "));

            BigDecimal totalVentas = (fechaInicio != null && fechaFin != null)
                    ? ventaService.obtenerTotalVentasPorFecha(fechaInicio, fechaFin)
                    : ventaService.obtenerTotalVentas();

            BigDecimal totalCompras = (fechaInicio != null && fechaFin != null)
                    ? compraService.obtenerTotalComprasPorFecha(fechaInicio, fechaFin)
                    : compraService.obtenerTotalCompras();

            document.add(new Paragraph("Ventas Totales: Q " + totalVentas, textFont));
            document.add(new Paragraph("Compras Totales: Q " + totalCompras, textFont));
            document.add(new Paragraph("Clientes Registrados: " + clienteService.countClientes(), textFont));
            document.add(new Paragraph("Productos Totales: " + productoService.countProductos(), textFont));
            document.add(new Paragraph("Proveedores Totales: " + proveedorService.countProveedores(), textFont));

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Ventas por Mes:", headerFont));
            Map<String, BigDecimal> ventasMes = (fechaInicio != null && fechaFin != null)
                    ? ventaService.obtenerVentasPorMes(fechaInicio, fechaFin)
                    : ventaService.obtenerVentasPorMes();
            PdfPTable tablaMes = new PdfPTable(2);
            tablaMes.addCell("Mes");
            tablaMes.addCell("Total (Q)");
            ventasMes.forEach((mes, total) -> {
                tablaMes.addCell(mes);
                tablaMes.addCell("Q " + total);
            });
            document.add(tablaMes);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Ventas por Año:", headerFont));
            Map<Integer, BigDecimal> ventasAnio = (fechaInicio != null && fechaFin != null)
                    ? ventaService.obtenerVentasPorAnio(fechaInicio, fechaFin)
                    : ventaService.obtenerVentasPorAnio();
            PdfPTable tablaAnio = new PdfPTable(2);
            tablaAnio.addCell("Año");
            tablaAnio.addCell("Total (Q)");
            ventasAnio.forEach((anio, total) -> {
                tablaAnio.addCell(String.valueOf(anio));
                tablaAnio.addCell("Q " + total);
            });
            document.add(tablaAnio);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Ventas por Categoría:", headerFont));
            Map<String, BigDecimal> ventasCat = (fechaInicio != null && fechaFin != null)
                    ? ventaService.obtenerVentasPorCategoria(fechaInicio, fechaFin)
                    : ventaService.obtenerVentasPorCategoria();
            PdfPTable tablaCat = new PdfPTable(2);
            tablaCat.addCell("Categoría");
            tablaCat.addCell("Total (Q)");
            ventasCat.forEach((cat, total) -> {
                tablaCat.addCell(cat);
                tablaCat.addCell("Q " + total);
            });
            document.add(tablaCat);

            document.close();

        } catch (DocumentException e) {
            throw new IOException("Error al generar el PDF del dashboard", e);
        }
    }
}
