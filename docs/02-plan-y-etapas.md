# Plan y etapas

Estimación en días-persona (dp), asumiendo ~14 h por semana por persona
(≈ 1.75 dp/semana). Carga total ~30 dp + colchón = ~35 dp.

| Etapa | Objetivo | Entregable principal | Carga | Semana |
| --- | --- | --- | --- | --- |
| 0 — Fundaciones | Repo listo para dos personas | Esqueleto modular, Modulith, CI, documentación | 1.5 dp | 1 |
| 1 — Acceso y seguridad | Login, roles y permisos reales | Pantallas de login/panel, CRUD de usuarios, cambio de contraseña | 2.5 dp | 2 |
| 2 — Catálogos y red | Datos maestros editables | CRUD especialidades, servicios, sucursales, consultorios, médicos, horarios, excepciones | 3 dp | 2-3 |
| 3 — Agenda y citas | El núcleo del sistema | Disponibilidad, alta de cita transaccional, estados, cancelación, reprogramación | 5 dp | 3-5 |
| 4 — Pacientes | Expediente base | Alta/edición/búsqueda de pacientes, contacto de emergencia, alergias, historia clínica | 3.5 dp | 4 (paralelo) |
| 5 — Portal del paciente | Autoservicio | Registro, ver/agendar/cancelar citas, perfil | 2 dp | 5-6 |
| 6 — Atención clínica | Consulta y receta | Consulta desde cita, signos vitales, diagnósticos CIE-10, recetas, estudios, evolución, vacunas | 4.5 dp | 6-7 |
| 7 — Cobros | Dinero | Tarifas con vigencia, recibos, pagos, notas de crédito | 3 dp | 8 |
| 8 — Recordatorios | Comunicación | Job de recordatorios por correo, plantillas, notificaciones, encuesta | 2 dp | 8-9 |
| 9 — Despliegue y operación | Ponerlo en el servidor | Contenedor detrás de un reverse proxy, backup `pg_dump`, monitoreo, hardening | 3 dp | 9-10 |

## Dependencias

- 1 → 2 → 3; 4 depende de 1 y puede ir en paralelo con 2-3; 5 depende de 3 y 4;
  6 depende de 4; 7 y 8 dependen de 6 y 3 respectivamente; 9 al final.
- La agenda (etapa 3) concentra el riesgo. Si se pasa de 5 dp, se recorta lista de
  espera y reprogramación automática, no las pruebas.

## Reglas de trabajo

- Ramas por etapa o feature: `etapa-N/...`, `agus/...`, `sergio/...`; PR a `main`.
- Ningún PR sin CI verde y sin revisión del otro.
- Las migraciones Flyway no se editan una vez aplicadas; se agrega una nueva.
- Credenciales fuera del repositorio, siempre.

## Reparto sugerido

- **Sergio:** dominio, agenda, concurrencia, pruebas de backend.
- **Agustín:** pantallas Thymeleaf, flujos de usuario, portal del paciente, UX.
- **Ambos:** revisión de PRs e infraestructura compartida.
