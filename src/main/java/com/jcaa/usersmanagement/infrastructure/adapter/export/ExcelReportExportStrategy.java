package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.export.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public final class ExcelReportExportStrategy implements ReportExportStrategy {

  @Override
  public ExportFormat supportedFormat() {
    return ExportFormat.EXCEL;
  }

  @Override
  public Path export(final ReportDocument document, final Path outputDirectory) {
    try {
      Files.createDirectories(outputDirectory);
      final String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
      final Path target = outputDirectory.resolve(document.fileBaseName() + "_" + timestamp + ".xlsx");

      try (Workbook workbook = new XSSFWorkbook()) {
        final Sheet sheet = workbook.createSheet("Reporte");

        final CellStyle headerStyle = workbook.createCellStyle();
        final Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        final Row titleRow = sheet.createRow(0);
        final Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("EDUCANDO S.A. - " + document.title());
        titleCell.setCellStyle(headerStyle);

        final Row headerRow = sheet.createRow(2);
        for (int i = 0; i < document.headers().size(); i++) {
          final Cell cell = headerRow.createCell(i);
          cell.setCellValue(document.headers().get(i));
          cell.setCellStyle(headerStyle);
        }

        int rowIdx = 3;
        for (final List<String> dataRow : document.rows()) {
          final Row row = sheet.createRow(rowIdx++);
          for (int colIdx = 0; colIdx < dataRow.size(); colIdx++) {
            row.createCell(colIdx).setCellValue(dataRow.get(colIdx));
          }
        }

        for (int i = 0; i < document.headers().size(); i++) {
          sheet.autoSizeColumn(i);
        }

        try (FileOutputStream fos = new FileOutputStream(target.toFile())) {
          workbook.write(fos);
        }
      }
      return target.toAbsolutePath();
    } catch (final Exception ex) {
      throw new IllegalStateException("Error exportando reporte Excel: " + ex.getMessage(), ex);
    }
  }
}
