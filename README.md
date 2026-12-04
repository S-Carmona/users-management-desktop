# Sistema de Gestión de Compras, Presupuesto e Inventario — Educando S.A. (CEA 8)

Aplicación de escritorio en consola (**Java 17**) construida bajo **Arquitectura Hexagonal (Ports & Adapters)** para la gestión de usuarios, proveedores y consultas/reportes del caso **Educando S.A. (CEA 8)**, conectada a **MySQL remoto en Aiven (SSL)**, exportación multiformato con **Patrón Strategy** y notificaciones vía **Brevo SMTP**.

---

## 1. Arquitectura y Ubicación de Evidencias

* **Scripts SQL (DDL y DML):** `src/main/resources/schema.sql`
* **Diagrama Entidad-Relación (DER) y Modelo Relacional:** `docs/DER_Educando_CEA8.pdf` y `docs/Modelo_Relacional_Educando_CEA8.png`
* **Plantilla de credenciales:** `src/main/resources/application.properties.example`
* **Puertos de salida:** `application/port/out/educando/` y `application/port/out/export/`
* **Adaptador JDBC:** `infrastructure/adapter/persistence/repository/educando/EducandoQueryRepositoryMySQL.java`
* **Estrategias de exportación (Strategy):** `infrastructure/adapter/export/` (`JsonReportExportStrategy`, `ExcelReportExportStrategy`, `PdfReportExportStrategy`)
* **Adaptador SMTP Brevo:** `infrastructure/adapter/email/BrevoAttachmentEmailAdapter.java`

---

## 2. Parámetros de Configuración (`application.properties`)

Para ejecutar el proyecto, copie `src/main/resources/application.properties.example` como `src/main/resources/application.properties` (ignorado por Git) y configure:

| Parámetro | Descripción | Ejemplo / Valor |
| :--- | :--- | :--- |
| `db.host` | Host del servidor MySQL remoto (Aiven) | `mysql-xxxx.aivencloud.com` |
| `db.port` | Puerto del servicio MySQL | `12345` |
| `db.name` | Base de datos del proyecto | `defaultdb` |
| `db.username` | Usuario de conexión | `avnadmin` |
| `db.password` | Contraseña de base de datos | `(credencial privada)` |
| `smtp.host` | Servidor SMTP externo (Brevo) | `smtp-relay.brevo.com` |
| `smtp.port` | Puerto STARTTLS | `587` |
| `smtp.username` | Usuario SMTP de Brevo | `xxxx@smtp-brevo.com` |
| `smtp.password` | Clave SMTP generada en Brevo | `(credencial privada)` |
| `smtp.from.address` | Correo remitente verificado en Brevo | `correo@dominio.edu.co` |
| `smtp.from.name` | Nombre visible del remitente | `Educando SA - Sistema de Gestion` |

---

## 3. Consultas SQL Implementadas (Opción 12 del Menú)

Todas las consultas utilizan **JDBC puro con `PreparedStatement`** (sin ORM) y responden directamente al modelo relacional de **Educando S.A.**:

1. **Consulta 1 — Catálogo de Bienes y Niveles de Stock (`JOIN` de 3 tablas)**
   * **Enunciado:** Listar los bienes registrados (`bien`, `categoria_bien`, `unidad_medida`) con su stock mínimo y nivel de reorden, filtrando por tipo de bien y categoría.
   * **Filtros:** `tipoBien` (`ACTIVO_FIJO`, `SUMINISTRO`, `TODOS`) y `categoria` (búsqueda parcial `LIKE` o vacía para todas).
   * **Resultado esperado (datos de prueba):** 4 bienes catalogados (`BIEN-001` a `BIEN-004`) con su categoría, unidad de medida, stock mínimo y nivel de reorden.
2. **Consulta 2 — Proveedores y Resumen de Operaciones (`LEFT JOIN`, `COUNT`, `LIKE`)**
   * **Enunciado:** Buscar proveedores por NIT o razón social y contabilizar las cotizaciones y órdenes de compra asociadas.
   * **Filtros:** `criterio` (NIT o nombre parcial, o vacío para listar todos).
   * **Resultado esperado (datos de prueba):** 3 proveedores (`TechEdu Colombia S.A.S.`, `Suministros del Caribe Ltda.`, `Mobiliario Escolar S.A.`) con sus respectivos conteos.
3. **Consulta 3 — Solicitudes de Compra Detalladas (`JOIN` de 4 tablas)**
   * **Enunciado:** Consultar las solicitudes de compra cruzando `solicitud_compra`, `empleado`, `centro_costos` y `rubro_presupuestal`.
   * **Filtros:** `estado` (`APROBADA`, `PENDIENTE`, `TODOS`).
   * **Resultado esperado (datos de prueba):** 4 solicitudes (`#1001` a `#1004`) detallando solicitante, cargo, centro de costos, rubro presupuestal, total y estado.
4. **Consulta 4 — Consolidado Presupuestal por Rubro (`LEFT JOIN`, `COUNT`, `SUM`, `GROUP BY`)**
   * **Enunciado:** Calcular por cada rubro presupuestal el presupuesto asignado, la cantidad de solicitudes, el monto comprometido (aprobado) y el saldo disponible.
   * **Filtros:** `anio` (ej. `2026` o `0` para todos los años).
   * **Resultado esperado (datos de prueba):** 3 rubros presupuestales (`Dotacion Tecnologica`, `Papeleria`, `Mobiliario`) mostrando presupuesto asignado, comprometido y saldo libre.
5. **Consulta 5 — Órdenes de Compra por Proveedor (`JOIN` de 4 tablas)**
   * **Enunciado:** Consultar las órdenes de compra emitidas cruzando `orden_compra`, `proveedor`, `cotizacion` y `empleado` aprobador.
   * **Filtros:** `estado` (`ENTREGADA`, `APROBADA`, `TODOS`).
   * **Resultado esperado (datos de prueba):** 3 órdenes de compra (`#9001` a `#9003`) indicando proveedor, solicitud origen, monto total, estado y director aprobador.
