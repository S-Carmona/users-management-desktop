package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.export.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class PdfReportExportStrategy implements ReportExportStrategy {

  @Override
  public ExportFormat supportedFormat() {
    return ExportFormat.PDF;
  }

  @Override
  public Path export(final ReportDocument document, final Path outputDirectory) {
    try {
      Files.createDirectories(outputDirectory);
      final String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
      final Path target = outputDirectory.resolve(document.fileBaseName() + "_" + timestamp + ".pdf");

      final Document pdf = new Document(PageSize.A4.rotate());
      try (FileOutputStream fos = new FileOutputStream(target.toFile())) {
        PdfWriter.getInstance(pdf, fos);
        pdf.open();

        final Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
        pdf.add(new Paragraph("EDUCANDO S.A. - " + document.title(), titleFont));
        pdf.add(new Paragraph("Generado: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
        pdf.add(Chunk.NEWLINE);

        final PdfPTable table = new PdfPTable(document.headers().size());
        table.setWidthPercentage(100);

        final Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        for (final String header : document.headers()) {
          final PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
          cell.setBackgroundColor(new Color(33, 78, 130));
          cell.setPadding(6);
          table.addCell(cell);
        }

        final Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
        for (final List<String> row : document.rows()) {
          for (final String value : row) {
            final PdfPCell cell = new PdfPCell(new Phrase(value == null ? "" : value, bodyFont));
            cell.setPadding(5);
            table.addCell(cell);
          }
        }

        pdf.add(table);
        pdf.close();
      }
      return target.toAbsolutePath();
    } catch (final Exception ex) {
      throw new IllegalStateException("Error exportando reporte PDF: " + ex.getMessage(), ex);
    }
  }
}
