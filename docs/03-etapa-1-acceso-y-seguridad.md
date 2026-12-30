# Etapa 1 — Acceso y seguridad

**Objetivo:** login con Spring Security, roles y permisos leídos de la base,
rutas protegidas, gestión de usuarios (admin/recepción) y cambio de contraseña.
Duración estimada: 2.5 dp.

**Definición de terminado:** se entra con el admin inicial, el panel exige sesión,
se puede crear un usuario recepción, cambiar la contraseña propia, y un usuario
inactivo no puede entrar. CI verde y pruebas mínimas.

---

## 1.1 Dependencias (`pom.xml`)

Agregar:

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
  <groupId>org.thymeleaf.extras</groupId>
  <artifactId>thymeleaf-extras-springsecurity6</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.security</groupId>
  <artifactId>spring-security-test</artifactId>
  <scope>test</scope>
</dependency>
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-database-postgresql</artifactId>
</dependency>
```

Verificar: `./mvnw -q dependency:tree | grep -E "security|flyway"`.

## 1.2 Migración V2 — semillas de seguridad (Flyway)

Configurar en `application.properties`:

```properties
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
spring.flyway.baseline-version=1
```

`src/main/resources/db/migration/V2__seed_seguridad.sql`:

- Insertar roles: `ADMIN`, `RECEPCION`, `MEDICO`, `PACIENTE`.
- Insertar permisos (códigos): `USUARIO_VER`, `USUARIO_CREAR`, `USUARIO_EDITAR`,
  `USUARIO_ELIMINAR`, `ROL_VER`, `PACIENTE_VER`, `PACIENTE_CREAR`,
  `PACIENTE_EDITAR`, `CITA_VER`, `CITA_CREAR`, `CITA_CANCELAR`,
  `CITA_REPROGRAMAR`, `AGENDA_VER`, `MEDICO_VER`, `MEDICO_EDITAR`,
  `CATALOGO_VER`, `CATALOGO_EDITAR`, `CONSULTA_VER`, `CONSULTA_CREAR`,
  `RECETA_CREAR`, `RECIBO_VER`, `RECIBO_CREAR`, `REPORTE_VER`.
- `roles_permisos`: ADMIN con todos; RECEPCION con pacientes, citas, agenda y
  `USUARIO_VER`/`USUARIO_CREAR` (o según criterio); MEDICO con agenda, consulta,
  receta, `CITA_VER`; PACIENTE sin permisos de panel (portal).
- Insertar con subconsultas por `codigo`/`nombre` para no depender de IDs.

**Importante:** ninguna contraseña en SQL. El admin inicial se crea por código
(paso 1.8).

## 1.3 Entidades del módulo `usuario`

Crear en `com.sergio.Consultoria.usuario`:

- `Usuario`: tabla `usuarios` (id, username, email, passwordHash → columna
  `password_hash`, activo, ultimoAcceso, creadoEn, actualizadoEn). `@ManyToMany(fetch = LAZY)`
  con `@JoinTable(name = "usuarios_roles", ...)` hacia `Rol`.
- `Rol`: tabla `roles` (id, nombre, descripcion), `@ManyToMany` con `Permiso`
  por `roles_permisos`.
- `Permiso`: tabla `permisos` (id, codigo, descripcion).
- Excluir `passwordHash` de `toString`. Usar `@Column` explícitos y
  `@CreatedDate` / `@LastModifiedDate` (auditoría JPA).
- Marcar las entidades como package-private (dentro del paquete del módulo) o
  dejarlas internas; el exterior solo usa servicios.

## 1.4 Repositorios

- `UsuarioRepository extends JpaRepository<Usuario, Long>`:
  `Optional<Usuario> findByUsernameIgnoreCase(String)`,
  `Optional<Usuario> findByEmailIgnoreCase(String)`,
  `boolean existsByUsernameIgnoreCase(String)`,
  `@EntityGraph(attributePaths = {"roles", "roles.permisos"})` en las consultas de login.
- `RolRepository`: `Optional<Rol> findByNombre(String)`.
- `PermisoRepository`: `Optional<Permiso> findByCodigo(String)`.

Recuerda: `open-in-view=false`; carga las colecciones con `@EntityGraph` o
consultas dentro de la transacción del servicio.

## 1.5 `UsuarioDetailsService`

Implementa `UserDetailsService`:

- Busca por username o email (case-insensitive).
- Construye `User.withUsername(...)` con `passwordHash`, `disabled(!activo)`.
- Authorities: `ROLE_<nombreRol>` por cada rol + el `codigo` de cada permiso
  (para `hasAuthority('CITA_CREAR')`). Roles para `hasRole('ADMIN')`.
- Opcional: `UsuarioDetails` propio con id y nombre para mostrarlo en plantillas.

## 1.6 `SecurityConfig`

En `usuario.security` (o `comun.config`):

- `@Bean PasswordEncoder` → `BCryptPasswordEncoder`.
- `@Bean SecurityFilterChain`:
  - `permitAll`: `/login`, `/css/**`, `/js/**`, `/img/**`, `/favicon.ico`, `/error`.
  - Todo lo demás: `authenticated()`.
  - `formLogin` con `loginPage("/login")`, `loginProcessingUrl("/login")`,
    `defaultSuccessUrl("/panel", true)`, `failureUrl("/login?error")`.
  - `logout` → `/login?logout`.
  - CSRF activo (los formularios Thymeleaf con `th:action` lo incluyen solos).
  - `sessionManagement`: fijación de sesión por defecto (cambio de id).
  - Success handler que actualiza `ultimo_acceso`.
- `@EnableMethodSecurity` para usar `@PreAuthorize`.

## 1.7 Pantallas de login y panel

- `AuthController`: `GET /login` (si ya está autenticado → `/panel`).
- `PanelController`: `GET /panel` (nombre de usuario, roles; placeholder del
  dashboard).
- `GET /` → redirige a `/panel`.
- Plantillas:
  - `templates/auth/login.html`: usuario/contraseña, mensajes `param.error` y
    `param.logout`, token CSRF con `th:action`.
  - `templates/panel/index.html`: saludo, roles, botón de salir (`form` POST a
    `/logout`).
  - Fragmento base (`templates/layout/base.html`) reutilizable.

## 1.8 Administrador inicial

`usuario.AdminBootstrap` (CommandLineRunner / ApplicationRunner):

- Si `usuarioRepository.count() == 0`:
  - nombre de usuario y contraseña desde variables de entorno
    (`APP_ADMIN_USERNAME`, `APP_ADMIN_PASSWORD`); sin valores por defecto y
    evitando nombres obvios como "admin",
  - asignar rol `ADMIN`.
- Idempotente: si ya hay usuarios no toca nada.
- Nunca loguear la contraseña ni dejar credenciales por defecto. Documentar en el
  README que ambas variables son obligatorias en el primer arranque.

## 1.9 Cambio de contraseña

- `GET /perfil/password` y `POST /perfil/password` (`@PreAuthorize("isAuthenticated()")`).
- DTO `CambioPasswordForm` con validación:
  - `@NotBlank` actual, nueva, confirmación;
  - nueva `@Size(min = 8, max = 72)`;
  - nueva distinta de la actual; confirmación coincide.
- Comprobar la actual con `passwordEncoder.matches`; guardar el nuevo hash.
- Mensaje de éxito y redirección a `/panel`.

## 1.10 Gestión de usuarios

Solo para quien tenga permiso:

- `GET /usuarios` (`USUARIO_VER`), `GET/POST /usuarios/nuevo` (`USUARIO_CREAR`),
  `GET/POST /usuarios/{id}` (`USUARIO_EDITAR`), `POST /usuarios/{id}/estado`
  (activar/desactivar).
- Campos: username único, email único (case-insensitive), contraseña inicial
  (BCrypt), activo, roles (checkbox).
- No permitir borrar el propio usuario ni desactivarlo; no dejar al sistema sin
  al menos un ADMIN activo.
- Al editar: la contraseña en blanco significa "no cambiar".

## 1.11 Pruebas

- `UsuarioDetailsServiceTest` (unitario, Mockito): authorities de rol y permisos;
  usuario inactivo → `disabled`.
- `ModularityTests` sigue verde.
- `@WebMvcTest` (slices) para `AuthController`: `GET /login` 200; `GET /panel`
  anónimo → redirección a `/login`.
- Pruebas de integración contra la BD de pruebas del servidor (perfil
  `integration`, etiquetadas `@Tag("integration")`, fuera del CI):
  - login con el usuario inicial;
  - login con contraseña incorrecta;
  - formulario sin CSRF → 403.
- Checklist manual: ver sección siguiente.

## 1.12 Criterios de aceptación (checklist)

- [ ] `GET /panel` sin sesión redirige a `/login`.
- [ ] Login con el administrador inicial funciona y crea la sesión.
- [ ] Dashboard muestra usuario y roles.
- [ ] Un usuario RECEPCION no puede abrir `/usuarios` (403) y ADMIN sí.
- [ ]Usuario inactivo no puede iniciar sesión.
- [ ] Cambio de contraseña: la vieja deja de funcionar, la nueva entra.
- [ ] Logout invalida la sesión.
- [ ] La BD guarda hashes bcrypt (`$2a$...`), nunca texto plano.
- [ ] POST sin token CSRF → 403.
- [ ] `./mvnw -B verify` verde en local y en CI.
- [ ] Sin credenciales en el diff.

## Endurecimiento (obligatorio en esta etapa)

- **Intentos de login:** limitar intentos fallidos por usuario + IP (por ejemplo
  5 en 15 minutos) y aplicar espera; no distinguir "usuario no existe" de
  "contraseña incorrecta" en el mensaje.
- **Sesión:** timeout por inactividad (30 min), invalidar la sesión al cambiar la
  contraseña, cookies `HttpOnly` + `SameSite=Lax`; detrás de un proxy con TLS,
  `server.forward-headers-strategy=framework` y cookies `Secure`.
- **HTTPS:** solo a través del reverse proxy con certificado; el panel no se
  expone por HTTP directo.
- **Errores:** sin stacktraces ni detalles técnicos hacia el usuario
  (`server.error.include-message=never`, `include-stacktrace=never`).
- **Auditoría:** registrar altas/bajas de usuarios, logins fallidos y cambios de
  contraseña en `auditoria_cambios`.
- **Dependencias:** Dependabot activo (Maven y GitHub Actions) y revisar alertas
  de seguridad en cada PR.
- **Secretos:** jamás en el repo; si se filtra una credencial, rotarla de
  inmediato. Ver `SECURITY.md`.

## Notas / riesgos

- Si el tiempo aprieta: el CRUD de usuarios (1.10) puede quedar como solo lectura
  + alta, y completar edición después; el resto es obligatorio.
- La prueba de contexto completa (`@SpringBootTest`) requiere BD; se habilita en
  el perfil de integración y no corre en CI.
