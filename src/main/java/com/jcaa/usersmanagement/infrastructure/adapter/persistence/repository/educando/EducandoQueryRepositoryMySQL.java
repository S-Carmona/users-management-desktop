package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.educando;

import com.jcaa.usersmanagement.application.port.out.educando.EducandoQueryRepositoryPort;
import com.jcaa.usersmanagement.domain.model.educando.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoQueryRepositoryMySQL implements EducandoQueryRepositoryPort {

  private final Connection connection;

  @Override
  public List<BienCatalogoRecord> findBienesByFiltro(
      final String tipoBien, final String categoria) {
    final String sql =
        """
        SELECT b.codigo_universal, b.nombre, b.tipo_bien,
               c.nombre AS categoria, u.nombre AS unidad,
               b.stock_minimo, b.nivel_reorden
        FROM bien b
        INNER JOIN categoria_bien c ON b.id_categoria = c.id_categoria
        INNER JOIN unidad_medida u ON b.id_unidad = u.id_unidad
        WHERE (? = 'TODOS' OR UPPER(b.tipo_bien) = UPPER(?))
          AND (? = '' OR UPPER(c.nombre) LIKE UPPER(?))
        ORDER BY b.codigo_universal ASC
        """;
    final String tipoParam = (tipoBien == null || tipoBien.isBlank()) ? "TODOS" : tipoBien.trim();
    final String catParam = (categoria == null) ? "" : categoria.trim();

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, tipoParam);
      ps.setString(2, tipoParam);
      ps.setString(3, catParam);
      ps.setString(4, "%" + catParam + "%");
      try (ResultSet rs = ps.executeQuery()) {
        final List<BienCatalogoRecord> list = new ArrayList<>();
        while (rs.next()) {
          list.add(
              new BienCatalogoRecord(
                  rs.getString("codigo_universal"),
                  rs.getString("nombre"),
                  rs.getString("tipo_bien"),
                  rs.getString("categoria"),
                  rs.getString("unidad"),
                  rs.getInt("stock_minimo"),
                  rs.getInt("nivel_reorden")));
        }
        return list;
      }
    } catch (SQLException ex) {
      throw new IllegalStateException("Error consultando catalogo de bienes: " + ex.getMessage(), ex);
    }
  }

  @Override
  public List<ProveedorEducandoRecord> findProveedoresByFiltro(final String criterio) {
    final String sql =
        """
        SELECT p.nit, p.nombre,
               COUNT(DISTINCT c.id_cotizacion) AS total_cotizaciones,
               COUNT(DISTINCT oc.nro_orden) AS total_ordenes
        FROM proveedor p
        LEFT JOIN cotizacion c ON p.nit = c.nit
        LEFT JOIN orden_compra oc ON p.nit = oc.nit
        WHERE p.nit LIKE ? OR UPPER(p.nombre) LIKE UPPER(?)
        GROUP BY p.nit, p.nombre
        ORDER BY p.nombre ASC
        """;
    final String term = "%" + (criterio == null ? "" : criterio.trim()) + "%";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, term);
      ps.setString(2, term);
      try (ResultSet rs = ps.executeQuery()) {
        final List<ProveedorEducandoRecord> list = new ArrayList<>();
        while (rs.next()) {
          list.add(
              new ProveedorEducandoRecord(
                  rs.getString("nit"),
                  rs.getString("nombre"),
                  rs.getInt("total_cotizaciones"),
                  rs.getInt("total_ordenes")));
        }
        return list;
      }
    } catch (SQLException ex) {
      throw new IllegalStateException("Error buscando proveedores: " + ex.getMessage(), ex);
    }
  }

  @Override
  public List<SolicitudCompraDetalleRecord> findSolicitudesByEstado(final String estado) {
    final String sql =
        """
        SELECT sc.nro_consecutivo, sc.fecha,
               e.nombre AS solicitante, e.cargo,
               cc.nombre AS centro_costos,
               rp.nombre AS rubro,
               sc.total, sc.estado
        FROM solicitud_compra sc
        INNER JOIN empleado e ON sc.cedula_empleado = e.cedula
        INNER JOIN centro_costos cc ON sc.id_cc = cc.id_cc
        INNER JOIN rubro_presupuestal rp ON sc.id_rubro = rp.id_rubro
        WHERE (? = 'TODOS' OR UPPER(sc.estado) = UPPER(?))
        ORDER BY sc.fecha DESC
        """;
    final String estParam = (estado == null || estado.isBlank()) ? "TODOS" : estado.trim();

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, estParam);
      ps.setString(2, estParam);
      try (ResultSet rs = ps.executeQuery()) {
        final List<SolicitudCompraDetalleRecord> list = new ArrayList<>();
        while (rs.next()) {
          list.add(
              new SolicitudCompraDetalleRecord(
                  rs.getInt("nro_consecutivo"),
                  rs.getDate("fecha").toLocalDate(),
                  rs.getString("solicitante"),
                  rs.getString("cargo"),
                  rs.getString("centro_costos"),
                  rs.getString("rubro"),
                  rs.getBigDecimal("total"),
                  rs.getString("estado")));
        }
        return list;
      }
    } catch (SQLException ex) {
      throw new IllegalStateException("Error consultando solicitudes de compra: " + ex.getMessage(), ex);
    }
  }

  @Override
  public List<RubroConsolidadoRecord> findConsolidadoPresupuestal(final int anio) {
    final String sql =
        """
        SELECT rp.id_rubro, rp.nombre, rp.anio, rp.presupuesto_asignado,
               COUNT(sc.nro_consecutivo) AS total_solicitudes,
               COALESCE(SUM(CASE WHEN sc.estado = 'APROBADA' THEN sc.total ELSE 0 END), 0) AS comprometido,
               (rp.presupuesto_asignado - COALESCE(SUM(CASE WHEN sc.estado = 'APROBADA' THEN sc.total ELSE 0 END), 0)) AS disponible
        FROM rubro_presupuestal rp
        LEFT JOIN solicitud_compra sc ON rp.id_rubro = sc.id_rubro
        WHERE (? = 0 OR rp.anio = ?)
        GROUP BY rp.id_rubro, rp.nombre, rp.anio, rp.presupuesto_asignado
        ORDER BY rp.id_rubro ASC
        """;

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setInt(1, anio);
      ps.setInt(2, anio);
      try (ResultSet rs = ps.executeQuery()) {
        final List<RubroConsolidadoRecord> list = new ArrayList<>();
        while (rs.next()) {
          list.add(
              new RubroConsolidadoRecord(
                  rs.getInt("id_rubro"),
                  rs.getString("nombre"),
                  rs.getInt("anio"),
                  rs.getBigDecimal("presupuesto_asignado"),
                  rs.getLong("total_solicitudes"),
                  rs.getBigDecimal("comprometido"),
                  rs.getBigDecimal("disponible")));
        }
        return list;
      }
    } catch (SQLException ex) {
      throw new IllegalStateException("Error generando consolidado presupuestal: " + ex.getMessage(), ex);
    }
  }

  @Override
  public List<OrdenCompraDetalleRecord> findOrdenesCompraByEstado(final String estado) {
    final String sql =
        """
        SELECT oc.nro_orden, oc.fecha_orden,
               p.nit, p.nombre AS proveedor,
               c.nro_consecutivo, oc.monto_total, oc.estado,
               e.nombre AS aprobador
        FROM orden_compra oc
        INNER JOIN proveedor p ON oc.nit = p.nit
        INNER JOIN cotizacion c ON oc.id_cotizacion = c.id_cotizacion
        INNER JOIN empleado e ON oc.cedula_aprobador = e.cedula
        WHERE (? = 'TODOS' OR UPPER(oc.estado) = UPPER(?))
        ORDER BY oc.nro_orden ASC
        """;
    final String estParam = (estado == null || estado.isBlank()) ? "TODOS" : estado.trim();

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, estParam);
      ps.setString(2, estParam);
      try (ResultSet rs = ps.executeQuery()) {
        final List<OrdenCompraDetalleRecord> list = new ArrayList<>();
        while (rs.next()) {
          list.add(
              new OrdenCompraDetalleRecord(
                  rs.getInt("nro_orden"),
                  rs.getDate("fecha_orden").toLocalDate(),
                  rs.getString("nit"),
                  rs.getString("proveedor"),
                  rs.getInt("nro_consecutivo"),
                  rs.getBigDecimal("monto_total"),
                  rs.getString("estado"),
                  rs.getString("aprobador")));
        }
        return list;
      }
    } catch (SQLException ex) {
      throw new IllegalStateException("Error consultando ordenes de compra: " + ex.getMessage(), ex);
    }
  }
}
