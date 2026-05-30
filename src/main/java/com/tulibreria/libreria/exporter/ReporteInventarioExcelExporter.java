package com.tulibreria.libreria.exporter;

import com.tulibreria.libreria.entity.Inventario;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.List;

public class ReporteInventarioExcelExporter {
    private final List<Inventario> listaInventario;

    public ReporteInventarioExcelExporter(List<Inventario> listaInventario) {
        this.listaInventario = listaInventario;
    }

    public void exportar(HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet hoja = workbook.createSheet("Inventario");

        Row filaCabecera = hoja.createRow(0);
        CellStyle estiloCabecera = workbook.createCellStyle();
        Font fuenteCabecera = workbook.createFont();
        fuenteCabecera.setBold(true);
        estiloCabecera.setFont(fuenteCabecera);

        String[] columnas = {"ID", "Producto", "Categoría", "Cantidad"};
        for (int i = 0; i < columnas.length; i++) {
            Cell celda = filaCabecera.createCell(i);
            celda.setCellValue(columnas[i]);
            celda.setCellStyle(estiloCabecera);
        }

        int filaIdx = 1;
        for (Inventario inv : listaInventario) {
            Row fila = hoja.createRow(filaIdx++);
            fila.createCell(0).setCellValue(inv.getId());
            fila.createCell(1).setCellValue(inv.getProducto().getNombre());
            fila.createCell(2).setCellValue(inv.getProducto().getCategoria().getNombre());
            fila.createCell(3).setCellValue(inv.getCantidad());
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}