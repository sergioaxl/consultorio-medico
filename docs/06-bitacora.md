# Bitácora

## 2026-12-29

- Se definió el sistema: gestión de consultorio médico (citas, expediente, cobros).
- Esquema PostgreSQL V1 aplicado en el servidor de desarrollo (52 tablas, 5 enums, exclusiones
  anti-traslape en `citas`). Base de datos del proyecto creada en el servidor de desarrollo.
- Entorno local listo: Temurin JDK 25 en `~/opt/jdk-25`, VS Code flatpak con
  extensiones de Java, repo clonado en `~/Proyectos/consultorio-medico`.
- Se decidió **monolito modular** con Spring Modulith; no microservicios.
- Rama `etapa-0/fundaciones`: esqueleto de módulos, `ModularityTests`, CI de
  GitHub Actions con JDK 25, plantilla de PR, `SECURITY.md`, Dependabot y esta
  documentación.
