# Sistema de Gestión de Consultorio Médico

Aplicación web para consultorios médicos: pacientes, agenda de citas, expediente
clínico y cobros. Monolito modular en Spring Boot.

## Stack

- Java 25, Maven (`./mvnw`)
- Spring Boot 4.2.1 (WebMVC, Thymeleaf, Data JPA, Validation)
- PostgreSQL 18 (servidor de desarrollo, por VPN del equipo)
- Spring Modulith 2.2.0

## Documentación

Empieza por [docs/README.md](docs/README.md).

## Cómo correr

Requisitos: JDK 25 y acceso a la base de datos del servidor de desarrollo.

```bash
export DB_URL=jdbc:postgresql://<host>:5432/<base>   # host y base del servidor (fuera del repo)
export DB_USER=<usuario>
export DB_PASSWORD=<password>
export APP_ADMIN_USERNAME=<usuario-admin>   # etapa 1
export APP_ADMIN_PASSWORD=<passw…min>        # etapa 1

./mvnw spring-boot:run
```

Compilar y probar:

```bash
./mvnw -B verify
```

## Módulos

`usuario`, `paciente`, `medico`, `agenda`, `clinica`, `cobro`, `notificacion` y
`comun`. Las reglas de dependencia las verifica `ModularityTests`.

## CI

GitHub Actions corre `./mvnw -B verify` en cada push y PR.
