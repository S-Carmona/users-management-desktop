package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.educando;

import com.jcaa.usersmanagement.application.port.out.educando.EducandoQueryPort;
import com.jcaa.usersmanagement.domain.model.educando.*;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoQueryRepositoryMySQL implements EducandoQueryPort {

  private static final String SQL_PROGRAMAS_FILTRO =
      """
      SELECT id, codigo, nombre, modalidad, valor_matricula, estado
      FROM programas_academicos
      WHERE (? = 'TODOS' OR estado = ?)
        AND (? = 'TODAS' OR modalidad = ?)
      ORDER BY nombre ASC
      """;

  private static final String SQL_ESTUDIANTES_BUSQUEDA =
      """
      SELECT id, documento, nombres, apellidos, email, telefono, estado
      FROM estudiantes
      WHERE documento LIKE ?
         OR nombres LIKE ?
         OR apellidos LIKE ?
      ORDER BY apellidos ASC, nombres ASC
      """;

  private static final String SQL_MATRICULAS_JOIN =
      """
      SELECT m.id AS matricula_id,
             m.periodo,
             m.fecha_matricula,
             e.documento,
             CONCAT(e.nombres, ' ', e.apellidos) AS estudiante,
             p.codigo AS codigo_programa,
             p.nombre AS nombre_programa,
             m.valor_total,
             m.estado AS estado_matricula
      FROM matriculas m
      INNER JOIN estudiantes e ON m.estudiante_id = e.id
      INNER JOIN programas_academicos p ON m.programa_id = p.id
      WHERE (? = 'TODOS' OR m.periodo = ?)
      ORDER BY m.fecha_matricula DESC
      """;

  private static final String SQL_CONSOLIDADO_PROGRAMAS =
      """
      SELECT p.codigo,
             p.nombre,
             p.modalidad,
             COUNT(DISTINCT m.id) AS total_matriculados,
             COALESCE(SUM(pg.monto), 0.00) AS total_recaudado
      FROM programas_academicos p
      LEFT JOIN matriculas m
             ON p.id = m.programa_id
            AND (? = 'TODAS' OR m.estado = ?)
      LEFT JOIN pagos pg
             ON m.id = pg.matricula_id
            AND pg.estado_pago = 'PAGADO'
      GROUP BY p.id, p.codigo, p.nombre, p.modalidad
      ORDER BY total_recaudado DESC, total_matriculados DESC
      """;

  private static final String SQL_PAGOS_DETALLE =
      """
      SELECT pg.id AS pago_id,
             pg.fecha_pago,
             e.documento,
             CONCAT(e.nombres, ' ', e.apellidos) AS estudiante,
             p.nombre AS programa,
             m.periodo,
             pg.monto,
             pg.metodo_pago,
             pg.estado_pago
      FROM pagos pg
      INNER JOIN matriculas m ON pg.matricula_id = m.id
      INNER JOIN estudiantes e ON m.estudiante_id = e.id
      INNER JOIN programas_academicos p ON m.programa_id = p.id
      WHERE (? = 'TODOS' OR pg.estado_pago = ?)
        AND (? = 'TODOS' OR pg.metodo_pago = ?)
      ORDER BY pg.fecha_pago DESC
      """;

  private final Connection connection;

  @Override
  public List<ProgramaAcademicoRecord> findProgramasByEstadoAndModalidad(
      final String estado, final String modalidad) {
    final List<ProgramaAcademicoRecord> results = new ArrayList<>();
    try (PreparedStatement ps = connection.prepareStatement(SQL_PROGRAMAS_FILTRO)) {
      ps.setString(1, estado);
      ps.setString(2, estado);
      ps.setString(3, modalidad);
      ps.setString(4, modalidad);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          results.add(
              new ProgramaAcademicoRecord(
                  rs.getString("id"),
                  rs.getString("codigo"),
                  rs.getString("nombre"),
                  rs.getString("modalidad"),
                  rs.getBigDecimal("valor_matricula"),
                  rs.getString("estado")));
        }
      }
      return results;
    } catch (final SQLException ex) {
      throw PersistenceException.becauseFindAllFailed(ex);
    }
  }

  @Override
  public List<EstudianteRecord> searchEstudiantesByDocumentoOrNombre(final String filtro) {
    final List<EstudianteRecord> results = new ArrayList<>();
    final String pattern = "%" + (filtro == null ? "" : filtro.trim()) + "%";
    try (PreparedStatement ps = connection.prepareStatement(SQL_ESTUDIANTES_BUSQUEDA)) {
      ps.setString(1, pattern);
      ps.setString(2, pattern);
      ps.setString(3, pattern);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          results.add(
              new EstudianteRecord(
                  rs.getString("id"),
                  rs.getString("documento"),
                  rs.getString("nombres"),
                  rs.getString("apellidos"),
                  rs.getString("email"),
                  rs.getString("telefono"),
                  rs.getString("estado")));
        }
      }
      return results;
    } catch (final SQLException ex) {
      throw PersistenceException.becauseFindAllFailed(ex);
    }
  }

  @Override
  public List<MatriculaDetalleRecord> findMatriculasByPeriodo(final String periodo) {
    final List<MatriculaDetalleRecord> results = new ArrayList<>();
    try (PreparedStatement ps = connection.prepareStatement(SQL_MATRICULAS_JOIN)) {
      ps.setString(1, periodo);
      ps.setString(2, periodo);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          results.add(
              new MatriculaDetalleRecord(
                  rs.getString("matricula_id"),
                  rs.getString("periodo"),
                  rs.getDate("fecha_matricula").toLocalDate(),
                  rs.getString("documento"),
                  rs.getString("estudiante"),
                  rs.getString("codigo_programa"),
                  rs.getString("nombre_programa"),
                  rs.getBigDecimal("valor_total"),
                  rs.getString("estado_matricula")));
        }
      }
      return results;
    } catch (final SQLException ex) {
      throw PersistenceException.becauseFindAllFailed(ex);
    }
  }

  @Override
  public List<ProgramaConsolidadoRecord> getConsolidadoFinancieroPorPrograma(
      final String estadoMatricula) {
    final List<ProgramaConsolidadoRecord> results = new ArrayList<>();
    try (PreparedStatement ps = connection.prepareStatement(SQL_CONSOLIDADO_PROGRAMAS)) {
      ps.setString(1, estadoMatricula);
      ps.setString(2, estadoMatricula);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          results.add(
              new ProgramaConsolidadoRecord(
                  rs.getString("codigo"),
                  rs.getString("nombre"),
                  rs.getString("modalidad"),
                  rs.getLong("total_matriculados"),
                  rs.getBigDecimal("total_recaudado")));
        }
      }
      return results;
    } catch (final SQLException ex) {
      throw PersistenceException.becauseFindAllFailed(ex);
    }
  }

  @Override
  public List<PagoDetalleRecord> findPagosByEstadoAndMetodo(
      final String estadoPago, final String metodoPago) {
    final List<PagoDetalleRecord> results = new ArrayList<>();
    try (PreparedStatement ps = connection.prepareStatement(SQL_PAGOS_DETALLE)) {
      ps.setString(1, estadoPago);
      ps.setString(2, estadoPago);
      ps.setString(3, metodoPago);
      ps.setString(4, metodoPago);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          results.add(
              new PagoDetalleRecord(
                  rs.getString("pago_id"),
                  rs.getDate("fecha_pago").toLocalDate(),
                  rs.getString("documento"),
                  rs.getString("estudiante"),
                  rs.getString("programa"),
                  rs.getString("periodo"),
                  rs.getBigDecimal("monto"),
                  rs.getString("metodo_pago"),
                  rs.getString("estado_pago")));
        }
      }
      return results;
    } catch (final SQLException ex) {
      throw PersistenceException.becauseFindAllFailed(ex);
    }
  }
}
