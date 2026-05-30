package com.tulibreria.libreria.exporter;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.tulibreria.libreria.entity.Inventario;
import jakarta.servlet.http.HttpServletResponse;

import com.lowagie.text.Font;
import java.awt.Color;
import java.io.IOException;
import java.util.List;

public class ReporteInventarioPdfExporter {
    private final List<Inventario> listaInventario;

    public ReporteInventarioPdfExporter(List<Inventario> listaInventario) {
        this.listaInventario = listaInventario;
    }

    public void exportar(HttpServletResponse response) throws IOException {
        Document documento = new Document(PageSize.A4);
        PdfWriter.getInstance(documento, response.getOutputStream());
        documento.open();

        Font fuenteTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, Color.BLUE);
        Paragraph titulo = new Paragraph("Reporte de Inventario", fuenteTitulo);
        titulo.setAlignment(Paragraph.ALIGN_CENTER);
        documento.add(titulo);
        documento.add(new Paragraph(" "));

        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(10);

        String[] encabezados = {"ID", "Producto", "Categoría", "Cantidad"};
        for (String encabezado : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(encabezado));
            celda.setBackgroundColor(Color.LIGHT_GRAY);
            celda.setPadding(5);
            tabla.addCell(celda);
        }

        for (Inventario inv : listaInventario) {
            tabla.addCell(inv.getId().toString());
            tabla.addCell(inv.getProducto().getNombre());
            tabla.addCell(inv.getProducto().getCategoria().getNombre());
            tabla.addCell(String.valueOf(inv.getCantidad()));
        }

        documento.add(tabla);
        documento.close();
    }
}
