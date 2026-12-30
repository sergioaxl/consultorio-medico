# Desarrollo local (equipo)

## Entorno ya instalado (2026-12-29)

- Fedora 45 (máquina de desarrollo del equipo).
- Git y JDK 25: el sistema solo trae el JRE, así que el JDK con `javac` está en
  `~/opt/jdk-25` (Temurin 25) y se activa en `~/.bashrc.d/java.sh` (`JAVA_HOME`).
- VS Code 1.148 (flatpak `com.visualstudio.code`) con las extensiones de Java:
  Java Pack, Maven, Gradle, Debugger, Test Runner, Dependency.
- VS Code ya apunta al JDK de `~/opt/jdk-25` en sus ajustes de usuario
  (`java.jdt.ls.java.home`, `java.configuration.runtimes`, terminal `JAVA_HOME`).

## Proyecto

- Ruta: `~/Proyectos/consultorio-medico`
- Remote: `git@github.com:sergioaxl/consultorio-medico.git`
- Compilar: `cd ~/Proyectos/consultorio-medico && ./mvnw -B verify`
  (la primera vez descarga dependencias; necesita internet).

Abrir en VS Code:

```bash
flatpak run com.visualstudio.code ~/Proyectos/consultorio-medico
```

## Variables de entorno de la BD

La BD está en el servidor de desarrollo por VPN del equipo. Credenciales fuera del
repo; si ya están cargadas en el terminal de VS Code se usan directo, y si no,
se exportan a mano:

```bash
export DB_URL=jdbc:postgresql://<host>:5432/<base>
export DB_USER=<usuario>
export DB_PASSWORD=<password>
```

Si el proyecto corre desde una terminal fuera de VS Code, hay que exportarlas en
esa terminal (no se guardan en el repo).

## Flujo de git

- `main` protegida: nada directo; todo por PR con revisión del otro y CI verde.
- Ramas: `etapa-N/<tema>`, `agus/<tema>`, `sergio/<tema>`.
- Antes de abrir PR: `git pull --ff-only`, `./mvnw -B verify`.

## CI (GitHub Actions)

`.github/workflows/ci.yml`: en cada push y PR, con JDK 25, `./mvnw -B verify`.
No necesita base de datos: las pruebas de integración van etiquetadas
`@Tag("integration")` y se corren a mano contra la BD de pruebas del servidor.

## Base de datos

Ver [04-base-de-datos.md](04-base-de-datos.md). Resumen: PostgreSQL 18 en el
servidor de desarrollo, base `<base>`, conexión por VPN del equipo.
