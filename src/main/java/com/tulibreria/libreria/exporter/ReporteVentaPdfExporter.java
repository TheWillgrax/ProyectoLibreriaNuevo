package com.tulibreria.libreria.exporter;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.tulibreria.libreria.entity.DetalleVenta;
import com.tulibreria.libreria.entity.Venta;

import jakarta.servlet.http.HttpServletResponse;
import com.lowagie.text.Font;
import java.awt.Color;
import java.io.IOException;
import java.util.List;

public class ReporteVentaPdfExporter {

    private final List<Venta> ventas;

    public ReporteVentaPdfExporter(List<Venta> ventas) {
        this.ventas = ventas;
    }

    public void export(HttpServletResponse response) throws IOException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();
        agregarTitulo(document);
        agregarTabla(document);
        document.close();
    }

    private void agregarTitulo(Document document) throws DocumentException {
        Font fontTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, Color.DARK_GRAY);
        Paragraph titulo = new Paragraph("Reporte de Ventas", fontTitulo);
        titulo.setAlignment(Paragraph.ALIGN_CENTER);
        titulo.setSpacingAfter(20);
        document.add(titulo);
    }

    private void agregarTabla(Document document) throws DocumentException {
        PdfPTable tabla = new PdfPTable(5);
        tabla.setWidthPercentage(100f);
        tabla.setSpacingBefore(10f);
        tabla.setWidths(new float[]{1.2f, 2.8f, 2f, 2f, 4f});

        agregarEncabezado(tabla);
        agregarFilas(tabla);

        document.add(tabla);
    }

    private void agregarEncabezado(PdfPTable tabla) {
        Font font = new Font(Font.HELVETICA, 12, Font.BOLD, Color.WHITE);
        Color fondo = new Color(46, 204, 113);

        String[] encabezados = {"ID", "Cliente", "Fecha", "Total (Q)", "Productos"};
        for (String encabezado : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(encabezado, font));
            celda.setBackgroundColor(fondo);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            celda.setPadding(6f);
            tabla.addCell(celda);
        }
    }

    private void agregarFilas(PdfPTable tabla) {
        Font font = new Font(Font.HELVETICA, 11);

        for (Venta venta : ventas) {
            tabla.addCell(new Phrase(String.valueOf(venta.getId()), font));
            tabla.addCell(new Phrase(venta.getCliente().getNombre(), font));
            tabla.addCell(new Phrase(venta.getFechaVenta().toString(), font));
            tabla.addCell(new Phrase("Q" + venta.getTotal(), font));

            StringBuilder productos = new StringBuilder();
            for (DetalleVenta d : venta.getDetalles()) {
                productos.append(d.getProducto().getNombre())
                        .append(" x").append(d.getCantidad())
                        .append("\n");
            }
            tabla.addCell(new Phrase(productos.toString(), font));
        }
    }
}
