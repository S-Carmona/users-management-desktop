# Sistema de Gestión Académica y Financiera — Educando S.A.

Aplicación de escritorio en **Java 17** construida bajo **Arquitectura Hexagonal (Ports & Adapters)** para la gestión de usuarios, proveedores y reportes académicos/financieros de **Educando S.A.**, conectada a **MySQL en la nube (Aiven con SSL)**, exportación multiformato mediante el **Patrón Strategy** y envío de reportes adjuntos vía **Brevo SMTP**.

## Arquitectura del Proyecto

* **Domain (`domain/`):** Modelos inmutables (`record`) para entidades académicas, reportes tabulares (`ReportDocument`) y formatos soportados (`ExportFormat`).
* **Application (`application/`):** Casos de uso (`port/in`), puertos de salida (`port/out`) y servicios (`EducandoReportService`, `ExportEducandoReportService`).
* **Infrastructure (`infrastructure/`):**
  * **Persistencia:** Repositorios JDBC con `PreparedStatement` contra Aiven MySQL (`EducandoQueryRepositoryMySQL`, `DatabaseConnectionFactory`).
  * **Exportación (Patrón Strategy):** Implementaciones para **JSON** (`JsonReportExportStrategy`), **Excel `.xlsx`** (`ExcelReportExportStrategy`) y **PDF** (`PdfReportExportStrategy`).
  * **Notificaciones SMTP:** Adaptador `BrevoAttachmentEmailAdapter` con `JavaMail` para envío de correos con adjuntos vía `smtp-relay.brevo.com`.
  * **Entrypoint CLI:** Interfaz de consola interactiva (`UserManagementCli`, `EducandoQueriesHandler`, `EducandoExportHandler`).

## Funcionalidades Principales

1. **Gestión de Usuarios y Proveedores:** CRUD completo con hashing BCrypt y validaciones Jakarta.
2. **Consultas SQL Parametrizadas (Opción 12):** Programas académicos, búsqueda de estudiantes, matrículas detalladas (`JOIN` 3 tablas), consolidado financiero (`COUNT` & `SUM`) e historial de pagos (`JOIN` 4 tablas).
3. **Exportación Multiformato + Brevo SMTP (Opción 13):** Generación en carpeta `exports/` (`.json`, `.xlsx`, `.pdf`) y envío opcional por correo electrónico con archivo adjunto.

## Flujo de Ramas (Git)

* `feat/remote-db-schema`: Conexión SSL a Aiven MySQL y script `schema.sql`.
* `feat/educando-sql-queries`: Consultas SQL parametrizadas con `JOIN` y agregaciones.
* `feat/export-strategy-brevo`: Patrón Strategy (JSON, Excel, PDF) y envío con adjuntos vía Brevo SMTP.
