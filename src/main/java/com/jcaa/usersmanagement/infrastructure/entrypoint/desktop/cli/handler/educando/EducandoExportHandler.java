package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.educando;

import com.jcaa.usersmanagement.application.port.in.export.ExportEducandoReportUseCase;
import com.jcaa.usersmanagement.domain.model.educando.*;
import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.EducandoController;
import java.nio.file.Path;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoExportHandler implements OperationHandler {

  private final EducandoController educandoController;
  private final ExportEducandoReportUseCase exportUseCase;
  private final ConsoleIO console;

  @Override
  public void handle() {
    console.println("\n  ======================================================");
    console.println("    Exportar Reportes (Strategy) + Envio Brevo SMTP");
    console.println("  ======================================================");
    console.println("    [1] Reporte de Programas Academicos");
    console.println("    [2] Reporte de Estudiantes");
    console.println("    [3] Reporte de Matriculas (JOIN 3 tablas)");
    console.println("    [4] Consolidado Financiero por Programa (COUNT & SUM)");
    console.println("    [5] Historial de Pagos (JOIN 4 tablas)");
    console.println("    [0] Volver");
    console.println("  ======================================================");

    final int reportOpt = console.readInt("  Seleccione reporte a exportar (0-5): ");
    if (reportOpt == 0) return;

    final ReportDocument document = buildReportDocument(reportOpt);
    if (document == null) {
      console.println("  Opcion de reporte invalida.");
      return;
    }

    console.println("\n  Seleccione formato de exportacion (Patron Strategy):");
    console.println("    [1] JSON (.json)");
    console.println("    [2] Excel (.xlsx)");
    console.println("    [3] PDF (.pdf)");
    final int fmtOpt = console.readInt("  Formato (1-3): ");

    final ExportFormat format =
        switch (fmtOpt) {
          case 1 -> ExportFormat.JSON;
          case 2 -> ExportFormat.EXCEL;
          case 3 -> ExportFormat.PDF;
          default -> null;
        };

    if (format == null) {
      console.println("  Formato invalido.");
      return;
    }

    final String sendMail =
        console.readOptional("  Desea enviarlo por correo con Brevo? (S/N): ").toUpperCase();

    if ("S".equals(sendMail)) {
      final String email = console.readRequired("  Correo destinatario: ");
      final Path generated = exportUseCase.exportAndSendByEmail(document, format, email);
      console.println("  Archivo generado: " + generated);
      console.println("  Correo enviado exitosamente via Brevo a: " + email);
    } else {
      final Path generated = exportUseCase.exportOnly(document, format);
      console.println("  Archivo exportado exitosamente en: " + generated);
    }
  }

  private ReportDocument buildReportDocument(final int opt) {
    return switch (opt) {
      case 1 -> {
        final List<ProgramaAcademicoRecord> data =
            educandoController.consultarProgramas("TODOS", "TODAS");
        yield new ReportDocument(
            "Programas Academicos",
            "educando_programas",
            List.of("Codigo", "Programa", "Modalidad", "Valor Matricula", "Estado"),
            data.stream()
                .map(
                    p ->
                        List.of(
                            p.codigo(),
                            p.nombre(),
                            p.modalidad(),
                            p.valorMatricula().toPlainString(),
                            p.estado()))
                .toList());
      }
      case 2 -> {
        final List<EstudianteRecord> data = educandoController.buscarEstudiantes("");
        yield new ReportDocument(
            "Listado de Estudiantes",
            "educando_estudiantes",
            List.of("Documento", "Nombres", "Apellidos", "Email", "Telefono", "Estado"),
            data.stream()
                .map(
                    e ->
                        List.of(
                            e.documento(),
                            e.nombres(),
                            e.apellidos(),
                            e.email(),
                            e.telefono() == null ? "" : e.telefono(),
                            e.estado()))
                .toList());
      }
      case 3 -> {
        final List<MatriculaDetalleRecord> data =
            educandoController.consultarMatriculasPorPeriodo("TODOS");
        yield new ReportDocument(
            "Matriculas Detalladas",
            "educando_matriculas",
            List.of("Periodo", "Fecha", "Documento", "Estudiante", "Programa", "Valor", "Estado"),
            data.stream()
                .map(
                    m ->
                        List.of(
                            m.periodo(),
                            m.fechaMatricula().toString(),
                            m.documentoEstudiante(),
                            m.nombreCompletoEstudiante(),
                            m.nombrePrograma(),
                            m.valorTotal().toPlainString(),
                            m.estadoMatricula()))
                .toList());
      }
      case 4 -> {
        final List<ProgramaConsolidadoRecord> data =
            educandoController.generarConsolidadoPorPrograma("TODAS");
        yield new ReportDocument(
            "Consolidado Financiero por Programa",
            "educando_consolidado_financiero",
            List.of("Codigo", "Programa", "Modalidad", "Total Matriculados", "Total Recaudado"),
            data.stream()
                .map(
                    c ->
                        List.of(
                            c.codigoPrograma(),
                            c.nombrePrograma(),
                            c.modalidad(),
                            String.valueOf(c.totalMatriculados()),
                            c.totalRecaudado().toPlainString()))
                .toList());
      }
      case 5 -> {
        final List<PagoDetalleRecord> data =
            educandoController.consultarPagos("TODOS", "TODOS");
        yield new ReportDocument(
            "Historial de Pagos",
            "educando_pagos",
            List.of("Fecha", "Documento", "Estudiante", "Programa", "Periodo", "Monto", "Metodo", "Estado"),
            data.stream()
                .map(
                    pg ->
                        List.of(
                            pg.fechaPago().toString(),
                            pg.documentoEstudiante(),
                            pg.nombreCompletoEstudiante(),
                            pg.nombrePrograma(),
                            pg.periodo(),
                            pg.monto().toPlainString(),
                            pg.metodoPago(),
                            pg.estadoPago()))
                .toList());
      }
      default -> null;
    };
  }
}
