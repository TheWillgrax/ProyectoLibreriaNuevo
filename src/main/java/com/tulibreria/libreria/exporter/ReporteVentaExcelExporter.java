package com.tulibreria.libreria.exporter;

import com.tulibreria.libreria.entity.DetalleVenta;
import com.tulibreria.libreria.entity.Venta;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.List;

public class ReporteVentaExcelExporter {

    private final List<Venta> ventas;
    private final XSSFWorkbook workbook;
    private Sheet sheet;

    public ReporteVentaExcelExporter(List<Venta> ventas) {
        this.ventas = ventas;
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
        sheet = workbook.createSheet("Ventas");
    }

    private void escribirCabecera() {
        Row row = sheet.createRow(0);
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);

        String[] columnas = {"ID", "Cliente", "Fecha", "Total (Q)", "Productos"};
        for (int i = 0; i < columnas.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(columnas[i]);
            cell.setCellStyle(style);
        }
    }

    private void escribirDatos() {
        int fila = 1;

        for (Venta venta : ventas) {
            Row row = sheet.createRow(fila++);
            row.createCell(0).setCellValue(venta.getId());
            row.createCell(1).setCellValue(venta.getCliente().getNombre());
            row.createCell(2).setCellValue(venta.getFechaVenta().toString());
            row.createCell(3).setCellValue(venta.getTotal().doubleValue());

            StringBuilder productos = new StringBuilder();
            for (DetalleVenta d : venta.getDetalles()) {
                productos.append(d.getProducto().getNombre())
                        .append(" x").append(d.getCantidad()).append(" / ");
            }
            row.createCell(4).setCellValue(productos.toString());
        }

        // Ajustar ancho de columnas
        for (int i = 0; i < 5; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
