package com.tulibreria.libreria.exporter;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.tulibreria.libreria.entity.DetalleVenta;
import com.tulibreria.libreria.entity.Venta;
import jakarta.servlet.http.HttpServletResponse;
import com.lowagie.text.Font;
import java.awt.Color;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FacturaPdfExporter {

    private final Venta venta;
    private final List<DetalleVenta> detalles;

    public FacturaPdfExporter(Venta venta, List<DetalleVenta> detalles) {
        this.venta = venta;
        this.detalles = detalles;
    }

    public void exportar(HttpServletResponse response) throws IOException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        agregarEncabezado(document);
        agregarTablaDetalles(document);
        agregarTotal(document);

        document.close();
    }

    private void agregarEncabezado(Document document) throws DocumentException {
        Font fontTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, Color.BLACK);
        Paragraph titulo = new Paragraph("Factura de Venta", fontTitulo);
        titulo.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(titulo);

        document.add(new Paragraph(" "));
        Font fontDatos = new Font(Font.HELVETICA, 12);
        String fechaFormateada = venta.getFechaVenta()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        document.add(new Paragraph("Cliente: " + venta.getCliente().getNombre(), fontDatos));
        document.add(new Paragraph("Fecha: " + fechaFormateada, fontDatos));
        document.add(new Paragraph("ID de Venta: " + venta.getId(), fontDatos));
        document.add(new Paragraph(" "));
    }

    private void agregarTablaDetalles(Document document) throws DocumentException {
        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(10);
        tabla.setWidths(new float[]{4f, 2f, 2f, 2f});

        agregarCeldaCabecera(tabla, "Producto");
        agregarCeldaCabecera(tabla, "Cantidad");
        agregarCeldaCabecera(tabla, "Precio Unitario");
        agregarCeldaCabecera(tabla, "Subtotal");

        for (DetalleVenta detalle : detalles) {
            tabla.addCell(detalle.getProducto().getNombre());
            tabla.addCell(String.valueOf(detalle.getCantidad()));
            tabla.addCell("Q " + detalle.getPrecioUnitario());
            BigDecimal subtotal = detalle.getPrecioUnitario()
                    .multiply(new BigDecimal(detalle.getCantidad()));
            tabla.addCell("Q " + subtotal);
        }

        document.add(tabla);
    }

    private void agregarCeldaCabecera(PdfPTable tabla, String texto) {
        PdfPCell celda = new PdfPCell();
        celda.setBackgroundColor(Color.LIGHT_GRAY);
        celda.setPadding(5);

        Font font = new Font(Font.HELVETICA, 12, Font.BOLD);
        celda.setPhrase(new Phrase(texto, font));

        tabla.addCell(celda);
    }

    private void agregarTotal(Document document) throws DocumentException {
        Font fontTotal = new Font(Font.HELVETICA, 14, Font.BOLD);
        Paragraph total = new Paragraph("Total: Q " + venta.getTotal(), fontTotal);
        total.setAlignment(Paragraph.ALIGN_RIGHT);
        total.setSpacingBefore(15);
        document.add(total);
    }
}
