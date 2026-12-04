package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.jcaa.usersmanagement.application.port.out.export.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonReportExportStrategy implements ReportExportStrategy {

  private final ObjectMapper mapper =
      new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

  @Override
  public ExportFormat supportedFormat() {
    return ExportFormat.JSON;
  }

  @Override
  public Path export(final ReportDocument document, final Path outputDirectory) {
    try {
      Files.createDirectories(outputDirectory);
      final String timestamp =
          LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
      final Path target =
          outputDirectory.resolve(document.fileBaseName() + "_" + timestamp + ".json");

      final List<Object> records = new ArrayList<>();
      for (final List<String> row : document.rows()) {
        final Map<String, String> item = new LinkedHashMap<>();
        for (int i = 0; i < document.headers().size(); i++) {
          item.put(document.headers().get(i), i < row.size() ? row.get(i) : "");
        }
        records.add(item);
      }

      final Map<String, Object> payload = new LinkedHashMap<>();
      payload.put("institucion", "Educando S.A.");
      payload.put("reporte", document.title());
      payload.put("totalRegistros", records.size());
      payload.put("datos", records);

      mapper.writeValue(target.toFile(), payload);
      return target.toAbsolutePath();
    } catch (final Exception ex) {
      throw new IllegalStateException("Error exportando reporte JSON: " + ex.getMessage(), ex);
    }
  }
}
