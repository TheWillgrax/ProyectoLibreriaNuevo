package com.tulibreria.libreria.exporter;

import com.tulibreria.libreria.entity.Compra;
import com.tulibreria.libreria.entity.DetalleCompra;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class ReporteCompraExcelExporter {

    private final List<Compra> compras;
    private final XSSFWorkbook workbook;
    private Sheet sheet;

    public ReporteCompraExcelExporter(List<Compra> compras) {
        this.compras = compras;
        this.workbook = new XSSFWorkbook();
    }

    public void export(HttpServletResponse response) throws IOException {
        crearHoja();
        escribirCabecera();
        escribirDatos();

        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
    }

    private void crearHoja() {
        sheet = workbook.createSheet("Compras");
    }

    private void escribirCabecera() {
        Row row = sheet.createRow(0);
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);

        String[] columnas = {"ID", "Proveedor", "Fecha", "Total (Q)", "Productos"};
        for (int i = 0; i < columnas.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(columnas[i]);
            cell.setCellStyle(style);
        }
    }

    private void escribirDatos() {
        int fila = 1;

        for (Compra compra : compras) {
            Row row = sheet.createRow(fila++);
            row.createCell(0).setCellValue(compra.getId());
            row.createCell(1).setCellValue(compra.getProveedor().getNombre());
            row.createCell(2).setCellValue(compra.getFechaCompra().toString());
            row.createCell(3).setCellValue(compra.getTotal().doubleValue());

            // Concatenar los productos
            StringBuilder productos = new StringBuilder();
            for (DetalleCompra d : compra.getDetalles()) {
                productos.append(d.getProducto().getNombre())
                        .append(" x").append(d.getCantidad()).append(" / ");
            }
            row.createCell(4).setCellValue(productos.toString());
        }

        // Autoajustar columnas
        for (int i = 0; i < 5; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
