package com.tulibreria.libreria.exporter;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.tulibreria.libreria.entity.Compra;
import com.tulibreria.libreria.entity.DetalleCompra;
import java.awt.Color;

import jakarta.servlet.http.HttpServletResponse;
import com.lowagie.text.Font; // ✅ ESTA ES LA CORRECTA

import java.io.IOException;
import java.util.List;

public class ReporteCompraPdfExporter {

    private final List<Compra> compras;

    public ReporteCompraPdfExporter(List<Compra> compras) {
        this.compras = compras;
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
        Paragraph titulo = new Paragraph("Reporte de Compras", fontTitulo);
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
        Color fondo = new Color(52, 152, 219);

        String[] encabezados = {"ID", "Proveedor", "Fecha", "Total (Q)", "Productos"};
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
        for (Compra compra : compras) {
            tabla.addCell(new Phrase(String.valueOf(compra.getId()), font));
            tabla.addCell(new Phrase(compra.getProveedor().getNombre(), font));
            tabla.addCell(new Phrase(compra.getFechaCompra().toString(), font));
            tabla.addCell(new Phrase("Q" + compra.getTotal(), font));

            StringBuilder productos = new StringBuilder();
            for (DetalleCompra detalle : compra.getDetalles()) {
                productos.append(detalle.getProducto().getNombre())
                        .append(" x").append(detalle.getCantidad())
                        .append("\n");
            }
            tabla.addCell(new Phrase(productos.toString(), font));
        }
    }
}
