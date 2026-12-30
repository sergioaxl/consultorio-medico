# Base de datos

## Dónde vive

- PostgreSQL 18 en el servidor de desarrollo (puerto 5432, contenedor del equipo).
- Acceso por VPN del equipo: `<host>:5432` (el host se comparte por canal privado, no se versiona).
- Base: `<base>`, dueño: rol de aplicación `<usuario>` (no superusuario).
- Las credenciales **no** están en este repo. Se comparten por canal privado con el equipo.
- El SQL del esquema vive en el servidor de desarrollo, fuera del repo.

## Esquema

52 tablas en 8 módulos funcionales:

| Bloque | Tablas |
| --- | --- |
| Seguridad y auditoría | usuarios, roles, usuarios_roles, permisos, roles_permisos, tokens_verificacion, auditoria_cambios |
| Personas y pacientes | personas, direcciones, pacientes, contactos_emergencia, alergias, historia_clinica, documentos_paciente, aseguradoras, polizas_paciente |
| Catálogos y red | sucursales, consultorios, especialidades, medicos, medicos_especialidades, servicios, medicamentos, diagnosticos_cie10, catalogo_vacunas |
| Agenda y citas | horarios_medico, excepciones_horario, citas, citas_historial_estados, citas_reprogramaciones, lista_espera, recordatorios_cita |
| Atención clínica | consultas, signos_vitales, diagnosticos_consulta, recetas, receta_detalles, ordenes_estudios, notas_evolucion, vacunas_aplicadas |
| Cobros | tarifas_servicio, recibos, recibo_detalles, pagos, notas_credito |
| Inventario | proveedores, lotes_inventario, movimientos_inventario |
| Comunicación | notificaciones, plantillas_mensaje, encuestas_satisfaccion, configuracion_sistema |

Piezas clave:

- 5 enums PostgreSQL: `estado_cita`, `estado_recibo`, `metodo_pago`, `canal_origen`, `tipo_dx`.
- Extensión `btree_gist` + dos exclusion constraints en `citas` (`ex_citas_medico_traslape`,
  `ex_citas_paciente_traslape`) que impiden citas activas traslapadas por médico y por
  paciente a nivel base de datos.
- `citas.codigo` único; `pacientes.numero_expediente` único; `usuarios.email` único por
  índice `lower(email)`.

## Migraciones (Flyway)

El esquema se aplicó a mano el 2026-12-29 (V1). Por eso, al agregar Flyway en la etapa 1:

- `spring.flyway.baseline-on-migrate=true` y `spring.flyway.baseline-version=1`.
- Las migraciones del repo arrancan en `V2__...`.
- No se re-aplica V1 ni se edita una migración ya aplicada.

## Conectar a mano (desde el servidor)

```bash
psql -h <host> -U <usuario> -d <base>
```

## Backups

Pendiente (etapa 9): `pg_dump` diario con rotación, por ejemplo:

```bash
docker exec <contenedor> pg_dump -U <superusuario> -Fc <base> > <carpeta-backups>/consultorio-$(date +%F).dump
```
