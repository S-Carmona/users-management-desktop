package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.educando;

import com.jcaa.usersmanagement.domain.model.educando.*;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.EducandoController;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoQueriesHandler implements OperationHandler {

  private final EducandoController controller;
  private final ConsoleIO console;

  @Override
  public void handle() {
    console.println("\n  ======================================================");
    console.println("    Consultas SQL Educando S.A. (PreparedStatement)");
    console.println("  ======================================================");
    console.println("    [1] Programas academicos (Filtro estado/modalidad)");
    console.println("    [2] Buscar estudiantes (Filtro documento/nombre)");
    console.println("    [3] Matriculas detalladas (JOIN 3 tablas + periodo)");
    console.println("    [4] Consolidado financiero por programa (COUNT & SUM)");
    console.println("    [5] Historial de pagos (JOIN 4 tablas + estado/metodo)");
    console.println("    [0] Volver al menu principal");
    console.println("  ======================================================");

    final int opt = console.readInt("  Seleccione consulta (0-5): ");
    switch (opt) {
      case 1 -> ejecutarConsultaProgramas();
      case 2 -> ejecutarBusquedaEstudiantes();
      case 3 -> ejecutarConsultaMatriculas();
      case 4 -> ejecutarConsolidadoProgramas();
      case 5 -> ejecutarConsultaPagos();
      case 0 -> console.println("  Volviendo...");
      default -> console.println("  Opcion invalida.");
    }
  }

  private void ejecutarConsultaProgramas() {
    final String estado =
        console.readOptional("  Estado (ACTIVE / INACTIVE / TODOS): ").toUpperCase();
    final String modalidad =
        console.readOptional("  Modalidad (PRESENCIAL / VIRTUAL / HIBRIDA / TODAS): ").toUpperCase();
    final List<ProgramaAcademicoRecord> list =
        controller.consultarProgramas(
            estado.isEmpty() ? "TODOS" : estado,
            modalidad.isEmpty() ? "TODAS" : modalidad);
    console.println("\n  Resultados (" + list.size() + " programa(s)):");
    list.forEach(
        p ->
            console.printf(
                "    - [%s] %s | %s | $%,.2f | %s%n",
                p.codigo(), p.nombre(), p.modalidad(), p.valorMatricula(), p.estado()));
  }

  private void ejecutarBusquedaEstudiantes() {
    final String filtro = console.readOptional("  Documento o nombre/apellido (Enter = todos): ");
    final List<EstudianteRecord> list = controller.buscarEstudiantes(filtro);
    console.println("\n  Resultados (" + list.size() + " estudiante(s)):");
    list.forEach(
        e ->
            console.printf(
                "    - CC %s | %s %s | %s | %s%n",
                e.documento(), e.nombres(), e.apellidos(), e.email(), e.estado()));
  }

  private void ejecutarConsultaMatriculas() {
    final String periodo =
        console.readOptional("  Periodo academico (ej. 2026-1 o TODOS): ").toUpperCase();
    final List<MatriculaDetalleRecord> list =
        controller.consultarMatriculasPorPeriodo(periodo.isEmpty() ? "TODOS" : periodo);
    console.println("\n  Resultados (" + list.size() + " matricula(s)):");
    list.forEach(
        m ->
            console.printf(
                "    - [%s] %s | %s (%s) -> %s | $%,.2f | %s%n",
                m.periodo(),
                m.fechaMatricula(),
                m.nombreCompletoEstudiante(),
                m.documentoEstudiante(),
                m.nombrePrograma(),
                m.valorTotal(),
                m.estadoMatricula()));
  }

  private void ejecutarConsolidadoProgramas() {
    final String estadoMat =
        console.readOptional("  Estado matricula (ACTIVA / FINALIZADA / TODAS): ").toUpperCase();
    final List<ProgramaConsolidadoRecord> list =
        controller.generarConsolidadoPorPrograma(estadoMat.isEmpty() ? "TODAS" : estadoMat);
    console.println("\n  Consolidado Financiero por Programa (" + list.size() + "):");
    list.forEach(
        c ->
            console.printf(
                "    - [%s] %s (%s) | Inscritos: %d | Recaudado: $%,.2f%n",
                c.codigoPrograma(),
                c.nombrePrograma(),
                c.modalidad(),
                c.totalMatriculados(),
                c.totalRecaudado()));
  }

  private void ejecutarConsultaPagos() {
    final String estado =
        console.readOptional("  Estado pago (PAGADO / PENDIENTE / TODOS): ").toUpperCase();
    final String metodo =
        console.readOptional("  Metodo (PSE / TRANSFERENCIA / TARJETA / EFECTIVO / TODOS): ")
            .toUpperCase();
    final List<PagoDetalleRecord> list =
        controller.consultarPagos(
            estado.isEmpty() ? "TODOS" : estado,
            metodo.isEmpty() ? "TODOS" : metodo);
    console.println("\n  Historial de Pagos (" + list.size() + "):");
    list.forEach(
        pg ->
            console.printf(
                "    - %s | %s (%s) | %s [%s] | $%,.2f | %s (%s)%n",
                pg.fechaPago(),
                pg.nombreCompletoEstudiante(),
                pg.documentoEstudiante(),
                pg.nombrePrograma(),
                pg.periodo(),
                pg.monto(),
                pg.metodoPago(),
                pg.estadoPago()));
  }
}
