# Flujo de trabajo

## Día 1 — cerrar la etapa 0 y abrir la etapa 1

1. En GitHub: abrir PR de `etapa-0/fundaciones` → `main`.
   Sergio revisa con el checklist del PR y se hace **squash merge**.
2. Cada uno actualiza su copia:
   ```bash
   git switch main
   git pull --ff-only
   ./mvnw -B verify
   ```
   Si falla el arranque, faltan las variables de entorno de la BD
   (se comparten por canal privado, nunca por el repo).
3. Crear los issues de la etapa 1 en GitHub (ver abajo) y asignarlos.

## Ramas, commits y PRs

- `main` no se toca directo: todo por PR con revisión del otro y CI verde.
- Una rama por tarea: `etapa-1/<tema>` (por ejemplo `etapa-1/seguridad-base`).
- PRs chicos, de una sola cosa, con el título en imperativo.
- Commits: `feat(...)`, `fix(...)`, `chore(...)`, `docs(...)`, `test(...)`.
- El que revisa comenta o aprueba; el autor no se auto-aprueba.
- Se integra con **squash merge** y se borra la rama.
- Si un PR toca comportamiento, actualiza la doc en el mismo PR.

## Tablero (GitHub Projects)

Columnas: `Backlog` → `En curso` → `En revisión` → `Hecho`.
Cada issue lleva módulo, criterio de aceptación y quién lo toma.

## Etapa 1 — issues sugeridos

1. **Backend de seguridad** (Sergio): dependencias de seguridad y Flyway,
   `V2__seed_seguridad.sql`, entidades `Usuario`/`Rol`/`Permiso`, repositorios.
2. **Configuración de Spring Security** (Sergio): `SecurityConfig`,
   `UsuarioDetailsService`, `PasswordEncoder`, actualización de `ultimo_acceso`.
3. **Plantillas de acceso** (Agustín): `layout/base`, `auth/login.html`,
   `panel/index.html`, estilos base. Se puede maquetar mientras sale el issue 2.
4. **Controladores de acceso** (Agustín): `AuthController`, `PanelController`,
   `AdminBootstrap`, cambio de contraseña. Depende de 2 y 3.
5. **Gestión de usuarios** (Agustín): listado, alta, edición y activar/desactivar,
   con `@PreAuthorize`. Depende de 4.
6. **Endurecimiento y pruebas** (ambos): límite de intentos, timeout de sesión,
   errores genéricos, auditoría, pruebas unitarias y de `@WebMvcTest`, checklist
   de aceptación completo.

## Ciclo diario

```bash
git switch main
git pull --ff-only
git switch -c etapa-1/<tema>
# ... trabajar ...
./mvnw -B verify
git add ...
git commit -m "feat(usuario): ..."
git push -u origin etapa-1/<tema>
```

Luego: abrir PR, mover el issue a `En revisión`, esperar la revisión del otro
(idealmente en menos de 24 h), corregir si hace falta, squash merge y borrar rama.

## Base de datos y secretos

- Credenciales e IPs de la BD **por canal privado**; nunca al repo.
- Variables locales: `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- Para pruebas de integración: base `consultorio_medico_test` en el servidor de
  desarrollo (se solicita al administrador).
- Ante un push accidental de un secreto: rotarlo de inmediato y avisar.

## Comunicación

- Decisiones técnicas: en el issue o PR correspondiente.
- Resumen semanal (qué se hizo, qué sigue, bloqueos): un renglón en
  `docs/06-bitacora.md` dentro de la PR de cada semana.
