# Arquitectura

## Decisión: monolito modular

El sistema es **un solo proyecto Spring Boot** organizado en módulos por dominio.
No es microservicios.

Razones (acordadas el 2026-12-29):

- Equipo de dos personas: microservicios multiplicarían el trabajo que no es de negocio.
- El dominio exige transacciones fuertes (cita → consulta → receta → recibo) y
  restricciones en una sola base PostgreSQL, ya montada en el servidor de desarrollo.
- Un solo despliegue detrás de un reverse proxy; la escala real es un consultorio.
- El monolito modular permite extraer un módulo después sin reescribir el núcleo.

## Mapa de módulos

| Módulo | Paquete | Responsabilidad | Etapa |
| --- | --- | --- | --- |
| `usuario` | `com.sergio.Consultoria.usuario` | Cuentas, roles, permisos, sesión, seguridad | 1 |
| `paciente` | `com.sergio.Consultoria.paciente` | Personas, pacientes, expediente base | 2-4 |
| `medico` | `com.sergio.Consultoria.medico` | Médicos, especialidades, servicios, consultorios, horarios | 2 |
| `agenda` | `com.sergio.Consultoria.agenda` | Disponibilidad, citas, estados, reprogramaciones, lista de espera | 3 |
| `clinica` | `com.sergio.Consultoria.clinica` | Consulta, signos vitales, diagnósticos, recetas, estudios | 6 |
| `cobro` | `com.sergio.Consultoria.cobro` | Tarifas, recibos, pagos, notas de crédito | 7 |
| `notificacion` | `com.sergio.Consultoria.notificacion` | Recordatorios, plantillas, notificaciones internas | 8 |
| `comun` | `com.sergio.Consultoria.comun` | Infraestructura compartida (config, auditoría, errores). Módulo abierto (`@ApplicationModule(type = OPEN)`). | 0 |

Los módulos son los paquetes de primer nivel bajo el paquete de la clase
`ConsultoriaApplication`.

## Reglas de dependencia

1. Un módulo solo puede usar las clases públicas de **su paquete raíz** de otro
   módulo. Los subpaquetes (`usuario.internal` o `usuario.web`) son privados.
2. Nada de acceder a repositorios o entidades JPA de otro módulo: se pasa por un
   servicio expuesto en el paquete raíz.
3. `comun` es el único módulo compartido; no debe contener lógica de negocio.
4. Las violaciones las detecta el test `ModularityTests` (Spring Modulith
   `ApplicationModules.verify()`). CI falla si alguien rompe una regla.

```
com.sergio.Consultoria
├── agenda/"       (módulo)
├── clinica/       (módulo)
├── cobro/         (módulo)
├── comun/         (módulo abierto / compartido)
├── medico/        (módulo)
├── notificacion/  (módulo)
├── paciente/      (módulo)
└── usuario/       (módulo)
```

## Stack

- Java 25, Maven (wrapper `./mvnw`)
- Spring Boot 4.2.1 (WebMVC, Thymeleaf, Validation, Data JPA, Security en etapa 1)
- Spring Modulith 2.2.0 (BOM importado)
- PostgreSQL 18 en el servidor de desarrollo (por VPN del equipo)
- Pruebas: JUnit 5 + Spring Boot Test; las de integración usan la BD de pruebas del servidor de desarrollo

## Por qué no microservicios (resumen)

Dos devs, una base compartida y transacciones que cruzan módulos hacen que
microservicios hoy solo agregue complejidad operativa. Lo que sí se puede
separar más adelante, sin tocar el núcleo: el envío de notificaciones
(`notificacion`) y reportes.
