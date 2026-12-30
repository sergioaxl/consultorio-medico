# Seguridad

Este repositorio es público. No se versiona nada que comprometa la seguridad del
proyecto.

## Reglas del repositorio

- Nunca commitear: contraseñas, tokens, llaves privadas, certificados, IPs
  internas, nombres de host, rutas de servidores ni dumps de base de datos.
- La configuración local va por variables de entorno; `application.properties`
  no lleva valores por defecto ni credenciales.
- `.gitignore` bloquea `.env`, `application-local.*`, llaves y certificados.
- Si una credencial se filtra: se rota de inmediato y se avisa al equipo; borrar el
  archivo no alcanza porque queda en el historial.
- Cada PR se revisa con el checklist de `PULL_REQUEST_TEMPLATE.md`.

## Reportar un problema de seguridad

No abrir un issue público. Avisar en privado a los mantenedores del proyecto y
describir el impacto y los pasos para reproducirlo.

## Medidas activas

- Spring Security con CSRF, sesiones seguras y BCrypt para contraseñas.
- Consultas parametrizadas vía Spring Data JPA (sin SQL concatenado).
- Validación de entrada con Bean Validation en los formularios.
- Dependabot revisa dependencias Maven y GitHub Actions cada semana.
- CI sin secretos: las pruebas de integración usan la BD de pruebas fuera del CI.
